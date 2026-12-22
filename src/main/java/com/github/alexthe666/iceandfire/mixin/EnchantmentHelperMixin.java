package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Which enchantments the enchanting table offers for the mod's items */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @WrapOperation(method = "getAvailableEnchantmentResults", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentCategory;canEnchant(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean iceandfire$canApply(EnchantmentCategory category, Item item, Operation<Boolean> original, @Local(argsOnly = true) ItemStack stack, @Local Enchantment enchantment) {
        return original.call(category, item) || item instanceof IForgeItem own && own.canApplyAtEnchantingTable(stack, enchantment);
    }
}
