package com.github.alexthe666.iceandfire.forge.common.util;

import java.util.function.Supplier;

public final class NonNullLazy<T> implements Supplier<T> {
    private Supplier<T> supplier;
    private T value;

    private NonNullLazy(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    public static <T> NonNullLazy<T> of(Supplier<T> supplier) {
        return new NonNullLazy<>(supplier);
    }

    @Override
    public synchronized T get() {
        if (this.supplier != null) {
            this.value = this.supplier.get();
            this.supplier = null;
        }
        return this.value;
    }
}
