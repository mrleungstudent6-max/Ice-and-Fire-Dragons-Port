package com.github.alexthe666.iceandfire.forge.common.util;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Forge's optional value of a capability; nothing here is lazy or gets invalidated. */
public final class LazyOptional<T> {
    private static final LazyOptional<?> EMPTY = new LazyOptional<>(null);
    private final T value;

    private LazyOptional(T value) {
        this.value = value;
    }

    public static <T> LazyOptional<T> of(Supplier<T> supplier) {
        return new LazyOptional<>(supplier.get());
    }

    @SuppressWarnings("unchecked")
    public static <T> LazyOptional<T> empty() {
        return (LazyOptional<T>) EMPTY;
    }

    public boolean isPresent() {
        return this.value != null;
    }

    public void ifPresent(Consumer<? super T> consumer) {
        if (this.value != null) {
            consumer.accept(this.value);
        }
    }

    public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
        return this.resolve().map(mapper);
    }

    public Optional<T> resolve() {
        return Optional.ofNullable(this.value);
    }

    public T orElse(T other) {
        return this.value != null ? this.value : other;
    }

    public <X extends Throwable> T orElseThrow(Supplier<? extends X> exception) throws X {
        if (this.value == null) {
            throw exception.get();
        }
        return this.value;
    }
}
