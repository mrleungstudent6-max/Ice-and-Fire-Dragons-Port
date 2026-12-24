package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.fabric.DropCapture;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingDeathEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** LivingDeathEvent of players, who do not die like other living entities, and their drops for LivingDropsEvent */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void iceandfire$die(DamageSource source, CallbackInfo ci) {
        if (MinecraftForge.EVENT_BUS.post(new LivingDeathEvent((ServerPlayer) (Object) this, source))) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean iceandfire$captureDrop(Level level, Entity drop, Operation<Boolean> original) {
        return DropCapture.capture((Entity) (Object) this, drop) || original.call(level, drop);
    }
}
