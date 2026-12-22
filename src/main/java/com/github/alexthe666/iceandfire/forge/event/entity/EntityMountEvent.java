package com.github.alexthe666.iceandfire.forge.event.entity;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import net.minecraft.world.entity.Entity;

@Cancelable
public class EntityMountEvent extends EntityEvent {
    private final Entity mounted;
    private final boolean mounting;

    public EntityMountEvent(Entity mounting, Entity mounted, boolean isMounting) {
        super(mounting);
        this.mounted = mounted;
        this.mounting = isMounting;
    }

    public net.minecraft.world.level.Level getLevel() {
        return this.getEntity().level();
    }

    public Entity getEntityMounting() {
        return this.getEntity();
    }

    public Entity getEntityBeingMounted() {
        return this.mounted;
    }

    public boolean isMounting() {
        return this.mounting;
    }

    public boolean isDismounting() {
        return !this.mounting;
    }
}
