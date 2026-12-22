package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingChangeTargetEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.MobSpawnEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** LivingChangeTargetEvent and MobSpawnEvent.FinalizeSpawn */
@Mixin(Mob.class)
public abstract class MobMixin {
    @WrapMethod(method = "setTarget")
    private void iceandfire$changeTarget(@Nullable LivingEntity target, Operation<Void> original) {
        LivingChangeTargetEvent event = new LivingChangeTargetEvent((Mob) (Object) this, target);
        if (!MinecraftForge.EVENT_BUS.post(event)) {
            original.call(event.getNewTarget());
        }
    }

    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void iceandfire$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag, CallbackInfoReturnable<SpawnGroupData> cir) {
        MinecraftForge.EVENT_BUS.post(new MobSpawnEvent.FinalizeSpawn((Mob) (Object) this));
    }
}
