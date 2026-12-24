package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.fabric.ClientItems;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The models and textures of the mod's armor */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @Unique
    private LivingEntity iceandfire$wearer;
    @Unique
    private ItemStack iceandfire$stack = ItemStack.EMPTY;
    @Unique
    private EquipmentSlot iceandfire$slot;

    @ModifyVariable(method = "renderArmorPiece", argsOnly = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V", shift = At.Shift.AFTER))
    private HumanoidModel<?> iceandfire$model(HumanoidModel<?> original, PoseStack poseStack, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<?> sameModel) {
        this.iceandfire$wearer = entity;
        this.iceandfire$slot = slot;
        this.iceandfire$stack = entity.getItemBySlot(slot);
        return ClientItems.armorModel(entity, this.iceandfire$stack, slot, original);
    }

    // The call, not the method: Fabric API answers inside the method first when the material's name has a namespace
    @WrapOperation(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;getArmorLocation(Lnet/minecraft/world/item/ArmorItem;ZLjava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation iceandfire$texture(HumanoidArmorLayer<?, ?, ?> layer, ArmorItem armor, boolean inner, @Nullable String type, Operation<ResourceLocation> original) {
        if (armor instanceof IForgeItem item && this.iceandfire$stack.is(armor)) {
            String texture = item.getArmorTexture(this.iceandfire$stack, this.iceandfire$wearer, this.iceandfire$slot, type);
            if (texture != null) {
                return new ResourceLocation(texture);
            }
        }
        return original.call(layer, armor, inner, type);
    }
}
