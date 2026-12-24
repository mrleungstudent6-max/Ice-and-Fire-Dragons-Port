package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingChangeTargetEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/** LivingChangeTargetEvent */
@Mixin(Mob.class)
public abstract class MobMixin {
    @WrapMethod(method = "setTarget")
    private void iceandfire$changeTarget(@Nullable LivingEntity target, Operation<Void> original) {
        LivingChangeTargetEvent event = new LivingChangeTargetEvent((Mob) (Object) this, target);
        if (!MinecraftForge.EVENT_BUS.post(event)) {
            original.call(event.getNewTarget());
        }
    }
}
