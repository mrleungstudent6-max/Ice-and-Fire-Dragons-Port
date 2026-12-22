package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.fabric.DropCapture;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.EntityMountEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** EntityMountEvent, and the drops captured for LivingDropsEvent */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    @Nullable
    private Entity vehicle;

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("RETURN"))
    private void iceandfire$mount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            MinecraftForge.EVENT_BUS.post(new EntityMountEvent((Entity) (Object) this, vehicle, true));
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void iceandfire$dismount(CallbackInfo ci) {
        if (this.vehicle != null) {
            MinecraftForge.EVENT_BUS.post(new EntityMountEvent((Entity) (Object) this, this.vehicle, false));
        }
    }

    @WrapOperation(method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean iceandfire$captureDrop(Level level, Entity drop, Operation<Boolean> original) {
        return DropCapture.capture((Entity) (Object) this, drop) || original.call(level, drop);
    }
}
