package com.github.alexthe666.iceandfire.forge.event.entity.living;

import com.github.alexthe666.iceandfire.forge.event.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;

public class LivingEvent extends EntityEvent {
    private final LivingEntity living;

    public LivingEvent(LivingEntity entity) {
        super(entity);
        this.living = entity;
    }

    @Override
    public LivingEntity getEntity() {
        return this.living;
    }

    public static class LivingTickEvent extends LivingEvent {
        public LivingTickEvent(LivingEntity entity) {
            super(entity);
        }
    }
}
