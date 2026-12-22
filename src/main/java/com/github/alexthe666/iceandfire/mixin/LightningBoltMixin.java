package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.EntityStruckByLightningEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** EntityStruckByLightningEvent */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"))
    private void iceandfire$struck(Entity entity, ServerLevel level, LightningBolt bolt, Operation<Void> original) {
        if (!MinecraftForge.EVENT_BUS.post(new EntityStruckByLightningEvent(entity, bolt))) {
            original.call(entity, level, bolt);
        }
    }
}
