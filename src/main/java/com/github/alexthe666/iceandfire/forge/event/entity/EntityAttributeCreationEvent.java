package com.github.alexthe666.iceandfire.forge.event.entity;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

public class EntityAttributeCreationEvent extends Event {
    public void put(EntityType<? extends LivingEntity> entity, AttributeSupplier.Builder attributes) {
        FabricDefaultAttributeRegistry.register(entity, attributes);
    }
}
