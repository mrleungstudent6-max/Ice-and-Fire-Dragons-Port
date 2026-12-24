package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.props.CapabilityHandler;
import com.github.alexthe666.iceandfire.entity.props.EntityData;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.fabric.DropCapture;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingAttackEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingDeathEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingDropsEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingEntityUseItemEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingFallEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingHurtEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The living entity events of Forge at the places of its patches, and the mod's own data of living entities */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements EntityDataProvider.Holder {
    @Shadow
    protected int useItemRemaining;

    @Shadow
    protected int lastHurtByPlayerTime;

    @Shadow
    @Nullable
    protected Player lastHurtByPlayer;

    @Unique
    private final EntityData iceandfire$entityData = new EntityData();

    @Override
    public EntityData iceandfire$getEntityData() {
        return this.iceandfire$entityData;
    }

    // Where Forge saves capabilities, so that worlds of the Forge version keep them
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void iceandfire$save(CompoundTag tag, CallbackInfo ci) {
        CompoundTag capabilities = tag.getCompound("ForgeCaps");
        capabilities.put(CapabilityHandler.ENTITY_DATA.toString(), this.iceandfire$entityData.serialize());
        tag.put("ForgeCaps", capabilities);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void iceandfire$load(CompoundTag tag, CallbackInfo ci) {
        CompoundTag capabilities = tag.getCompound("ForgeCaps");
        if (capabilities.contains(CapabilityHandler.ENTITY_DATA.toString())) {
            this.iceandfire$entityData.deserialize(capabilities.getCompound(CapabilityHandler.ENTITY_DATA.toString()));
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void iceandfire$tick(CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent((LivingEntity) (Object) this));
    }

    // Players have their own place, before the damage is scaled by the difficulty (PlayerMixin)
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void iceandfire$attacked(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player) && MinecraftForge.EVENT_BUS.post(new LivingAttackEvent(self, source, amount))) {
            cir.setReturnValue(false);
        }
    }

    // Forge counts a hit by any tamed animal as one of its owner, for the experience and the loot; the game only does for wolves
    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;getEntity()Lnet/minecraft/world/entity/Entity;", ordinal = 0))
    private void iceandfire$hurtByTamed(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.getEntity() instanceof TamableAnimal animal && animal.isTame()) {
            this.lastHurtByPlayerTime = 100;
            this.lastHurtByPlayer = animal.getOwner() instanceof Player owner ? owner : null;
        }
    }

    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float iceandfire$hurt(LivingEntity self, DamageSource source, float amount, Operation<Float> original) {
        LivingHurtEvent event = new LivingHurtEvent(self, source, amount);
        return original.call(self, source, MinecraftForge.EVENT_BUS.post(event) ? 0F : Math.max(0F, event.getAmount()));
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void iceandfire$die(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player) && MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(self, source))) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "causeFallDamage")
    private boolean iceandfire$fall(float distance, float multiplier, DamageSource source, Operation<Boolean> original) {
        LivingFallEvent event = new LivingFallEvent((LivingEntity) (Object) this, distance, multiplier);
        return !MinecraftForge.EVENT_BUS.post(event) && original.call(event.getDistance(), event.getDamageMultiplier(), source);
    }

    @Inject(method = "updateUsingItem", at = @At("HEAD"))
    private void iceandfire$useTick(ItemStack stack, CallbackInfo ci) {
        if (!stack.isEmpty()) {
            LivingEntityUseItemEvent.Tick event = new LivingEntityUseItemEvent.Tick((LivingEntity) (Object) this, stack, this.useItemRemaining);
            MinecraftForge.EVENT_BUS.post(event);
            this.useItemRemaining = event.getDuration();
        }
    }

    // Wrapped, not HEAD and TAIL: an exception in the loot would leave the capture open and swallow every later drop
    @WrapMethod(method = "dropAllDeathLoot")
    private void iceandfire$drops(DamageSource source, Operation<Void> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        DropCapture.start(self);
        List<ItemEntity> drops;
        try {
            original.call(source);
        } finally {
            drops = DropCapture.stop(self);
        }
        if (drops != null && !MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(self, source, drops))) {
            drops.forEach(self.level()::addFreshEntity);
        }
    }

    @Inject(method = "canDisableShield", at = @At("HEAD"), cancellable = true)
    private void iceandfire$canDisableShield(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack stack = self.getMainHandItem();
        if (stack.getItem() instanceof IForgeItem item) {
            cir.setReturnValue(item.canDisableShield(stack, ItemStack.EMPTY, self, self));
        }
    }
}
