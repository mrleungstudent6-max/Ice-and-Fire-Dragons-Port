package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingAttackEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingHurtEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.player.AttackEntityEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.player.PlayerInteractEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The player events of Forge at the places of its patches */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void iceandfire$attacked(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftForge.EVENT_BUS.post(new LivingAttackEvent((Player) (Object) this, source, amount))) {
            cir.setReturnValue(false);
        }
    }

    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float iceandfire$hurt(Player self, DamageSource source, float amount, Operation<Float> original) {
        LivingHurtEvent event = new LivingHurtEvent(self, source, amount);
        return original.call(self, source, MinecraftForge.EVENT_BUS.post(event) ? 0F : Math.max(0F, event.getAmount()));
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void iceandfire$attack(Entity target, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(self, target))) {
            ci.cancel();
            return;
        }
        ItemStack stack = self.getMainHandItem();
        if (stack.getItem() instanceof IForgeItem item && item.onLeftClickEntity(stack, self, target)) {
            ci.cancel();
        }
    }

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void iceandfire$interact(Entity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Player self = (Player) (Object) this;
        if (!self.isSpectator()) {
            PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(self, hand, target);
            if (MinecraftForge.EVENT_BUS.post(event)) {
                cir.setReturnValue(event.getCancellationResult());
            }
        }
    }
}
