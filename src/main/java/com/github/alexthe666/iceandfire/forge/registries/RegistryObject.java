package com.github.alexthe666.iceandfire.forge.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class RegistryObject<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final ResourceKey<T> key;
    private T value;
    private Holder<T> holder;

    @SuppressWarnings("unchecked")
    RegistryObject(ResourceLocation id, ResourceKey<? extends Registry<?>> registry) {
        this.id = id;
        this.key = ResourceKey.create((ResourceKey<? extends Registry<T>>) registry, id);
    }

    void set(T value, Holder<T> holder) {
        this.value = value;
        this.holder = holder;
    }

    @Override
    public T get() {
        if (this.value == null) {
            throw new NullPointerException("Registry Object not present: " + this.id);
        }
        return this.value;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public ResourceKey<T> getKey() {
        return this.key;
    }

    public Optional<Holder<T>> getHolder() {
        return Optional.ofNullable(this.holder);
    }

    public boolean isPresent() {
        return this.value != null;
    }

    public void ifPresent(Consumer<? super T> consumer) {
        if (this.value != null) {
            consumer.accept(this.value);
        }
    }
}
