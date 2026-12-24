package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingChangeTargetEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import org.spongepowered.asm.mixin.Mixin;

/** LivingChangeTargetEvent for the mobs with a brain */
@Mixin(StartAttacking.class)
public abstract class StartAttackingMixin {
    @WrapMethod(method = "setAttackTarget")
    private static void iceandfire$changeTarget(Mob mob, LivingEntity target, Operation<Void> original) {
        LivingChangeTargetEvent event = new LivingChangeTargetEvent(mob, target);
        if (!MinecraftForge.EVENT_BUS.post(event)) {
            original.call(mob, event.getNewTarget());
        }
    }
}
