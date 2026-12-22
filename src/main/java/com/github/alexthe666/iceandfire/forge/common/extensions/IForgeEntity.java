package com.github.alexthe666.iceandfire.forge.common.extensions;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
/** The entity hooks only Forge has, for the mod's own entities; mixins call them where Forge calls its own. */
public interface IForgeEntity {
    default boolean shouldRiderSit() {
        return true;
    }

    /** What Forge asks of any vehicle */
    static boolean shouldRiderSit(@Nullable Entity vehicle) {
        return vehicle != null && (!(vehicle instanceof IForgeEntity own) || own.shouldRiderSit());
    }

    default void onAddedToWorld() {
    }

    default void onRemovedFromWorld() {
    }
}
