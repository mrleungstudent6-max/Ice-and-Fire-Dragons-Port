package com.github.alexthe666.iceandfire.forge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Collects the mod's objects of one registry; {@link #register()} puts them in, in the order they were declared. */
public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String modid;
    private final Map<RegistryObject<T>, Supplier<? extends T>> entries = new LinkedHashMap<>();

    private DeferredRegister(Registry<T> registry, String modid) {
        this.registry = registry;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(IForgeRegistry<T> registry, String modid) {
        return new DeferredRegister<>(registry.vanilla(), modid);
    }

    @SuppressWarnings("unchecked")
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String modid) {
        return new DeferredRegister<>((Registry<T>) Registry.REGISTRY.get(key.location()), modid);
    }

    @SuppressWarnings("unchecked")
    public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
        RegistryObject<I> object = new RegistryObject<>(new ResourceLocation(this.modid, name), this.registry.key());
        if (this.entries.putIfAbsent((RegistryObject<T>) object, supplier) != null) {
            throw new IllegalArgumentException("Duplicate registration " + name);
        }
        return object;
    }

    public void register() {
        this.entries.forEach((object, supplier) -> {
            T value = supplier.get();
            Registry.register(this.registry, object.getId(), value);
            object.set(value, this.registry.getHolderOrThrow(object.getKey()));
        });
    }

    public Collection<RegistryObject<T>> getEntries() {
        return Collections.unmodifiableSet(this.entries.keySet());
    }
}
