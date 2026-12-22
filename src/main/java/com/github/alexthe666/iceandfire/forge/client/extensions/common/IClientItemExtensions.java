package com.github.alexthe666.iceandfire.forge.client.extensions.common;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** The client side of an item: its armor model or its own renderer */
public interface IClientItemExtensions {
    /** @return the model to wear, or the given one */
    @NotNull
    default HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        return original;
    }

    @Nullable
    default BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return null;
    }
}
