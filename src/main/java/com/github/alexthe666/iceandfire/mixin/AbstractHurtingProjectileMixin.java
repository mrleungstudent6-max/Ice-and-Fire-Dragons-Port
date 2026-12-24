package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.event.ForgeEventFactory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** ProjectileImpactEvent */
@Mixin(AbstractHurtingProjectile.class)
public abstract class AbstractHurtingProjectileMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractHurtingProjectile;onHit(Lnet/minecraft/world/phys/HitResult;)V"))
    private void iceandfire$impact(AbstractHurtingProjectile projectile, HitResult hit, Operation<Void> original) {
        if (hit.getType() == HitResult.Type.MISS || !ForgeEventFactory.onProjectileImpact(projectile, hit)) {
            original.call(projectile, hit);
        }
    }
}
