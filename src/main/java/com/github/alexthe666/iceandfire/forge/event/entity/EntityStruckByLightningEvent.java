package com.github.alexthe666.iceandfire.forge.event.entity;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;

@Cancelable
public class EntityStruckByLightningEvent extends EntityEvent {
    private final LightningBolt lightning;

    public EntityStruckByLightningEvent(Entity entity, LightningBolt lightning) {
        super(entity);
        this.lightning = lightning;
    }

    public LightningBolt getLightning() {
        return this.lightning;
    }
}
