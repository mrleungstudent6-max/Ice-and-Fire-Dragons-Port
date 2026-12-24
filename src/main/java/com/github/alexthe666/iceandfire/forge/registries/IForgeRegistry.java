package com.github.alexthe666.iceandfire.forge.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Forge's view of a vanilla registry. */
public record IForgeRegistry<T>(Registry<T> vanilla) {
    public T getValue(ResourceLocation id) {
        return this.vanilla.get(id);
    }

    public ResourceLocation getKey(T value) {
        // Forge answers null for unregistered values where defaulted registries answer their default
        return this.vanilla.getResourceKey(value).map(ResourceKey::location).orElse(null);
    }

    public Optional<ResourceKey<T>> getResourceKey(T value) {
        return this.vanilla.getResourceKey(value);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.vanilla.key();
    }

    public boolean containsKey(ResourceLocation id) {
        return this.vanilla.containsKey(id);
    }

    public Collection<T> getValues() {
        return this.vanilla.stream().toList();
    }

    public java.util.Set<java.util.Map.Entry<ResourceKey<T>, T>> getEntries() {
        return this.vanilla.entrySet();
    }

    public Optional<Holder<T>> getHolder(T value) {
        return this.vanilla.getResourceKey(value).flatMap(this.vanilla::getHolder);
    }

    public void register(ResourceLocation id, T value) {
        Registry.register(this.vanilla, id, value);
    }

    public Tags<T> tags() {
        return new Tags<>(this.vanilla);
    }

    public record Tags<T>(Registry<T> vanilla) {
        public Tag<T> getTag(TagKey<T> key) {
            return new Tag<>(this.vanilla.getTag(key).<HolderSet<T>>map(set -> set).orElseGet(HolderSet::direct));
        }
    }

    public record Tag<T>(HolderSet<T> holders) implements Iterable<T> {
        public boolean contains(T value) {
            return this.stream().anyMatch(v -> v == value);
        }

        public Stream<T> stream() {
            return this.holders.stream().map(Holder::value);
        }

        public boolean isEmpty() {
            return this.holders.size() == 0;
        }

        public int size() {
            return this.holders.size();
        }

        public Optional<T> getRandomElement(net.minecraft.util.RandomSource random) {
            return this.holders.getRandomElement(random).map(Holder::value);
        }

        @Override
        public java.util.Iterator<T> iterator() {
            List<T> list = this.stream().toList();
            return list.iterator();
        }
    }
}
