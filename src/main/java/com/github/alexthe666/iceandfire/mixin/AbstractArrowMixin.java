package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.event.ForgeEventFactory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** ProjectileImpactEvent */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Unique
    private boolean iceandfire$impactCanceled;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;onHit(Lnet/minecraft/world/phys/HitResult;)V"))
    private void iceandfire$impact(AbstractArrow projectile, HitResult hit, Operation<Void> original) {
        this.iceandfire$impactCanceled = hit.getType() != HitResult.Type.MISS && ForgeEventFactory.onProjectileImpact(projectile, hit);
        if (!this.iceandfire$impactCanceled) {
            original.call(projectile, hit);
        }
    }

    // A piercing arrow would look for its next target and find the same one for ever: end the search, as Forge does
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;getPierceLevel()B"))
    private byte iceandfire$endSearch(AbstractArrow projectile, Operation<Byte> original) {
        return this.iceandfire$impactCanceled ? 0 : original.call(projectile);
    }
}
