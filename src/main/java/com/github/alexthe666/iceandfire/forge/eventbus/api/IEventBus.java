package com.github.alexthe666.iceandfire.forge.eventbus.api;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * A small event bus with the behaviour of Forge's: listeners of the superclasses of an event are called too, in the order
 * of their priority, and a cancelled event skips the remaining listeners that did not ask for cancelled events.
 */
public final class IEventBus {
    private record Listener(Class<?> type, EventPriority priority, boolean receiveCanceled, Consumer<Event> call) {
    }

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Map<Class<?>, Listener[]> byEvent = new ConcurrentHashMap<>();

    /** An instance: its non-static @SubscribeEvent methods; a class: the static ones */
    public void register(Object target) {
        boolean statics = target instanceof Class<?>;
        Class<?> owner = statics ? (Class<?>) target : target.getClass();
        for (Method method : owner.getMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || Modifier.isStatic(method.getModifiers()) != statics) {
                continue;
            }
            Class<?> type = method.getParameterTypes()[0];
            MethodHandle handle;
            try {
                MethodHandle raw = MethodHandles.publicLookup().unreflect(method);
                handle = (statics ? raw : raw.bindTo(target)).asType(java.lang.invoke.MethodType.methodType(void.class, Event.class));
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException("Cannot listen with " + method, e);
            }
            this.add(new Listener(type, annotation.priority(), annotation.receiveCanceled(), event -> {
                try {
                    handle.invokeExact(event);
                } catch (Throwable t) {
                    if (t instanceof RuntimeException runtime) throw runtime;
                    if (t instanceof Error error) throw error;
                    throw new RuntimeException(t);
                }
            }));
        }
    }

    public <T extends Event> void addListener(Class<T> type, Consumer<T> listener) {
        this.add(new Listener(type, EventPriority.NORMAL, false, event -> listener.accept(type.cast(event))));
    }

    private synchronized void add(Listener listener) {
        this.listeners.add(listener);
        this.byEvent.clear();
    }

    /** @return whether the event was cancelled */
    public boolean post(Event event) {
        Listener[] list = this.byEvent.get(event.getClass());
        if (list == null) {
            list = this.listeners.stream().filter(l -> l.type().isInstance(event))
                    .sorted(Comparator.comparing(Listener::priority)).toArray(Listener[]::new);
            this.byEvent.put(event.getClass(), list);
        }
        for (Listener listener : list) {
            if (!event.isCanceled() || listener.receiveCanceled()) {
                listener.call().accept(event);
            }
        }
        return event.isCanceled();
    }
}
