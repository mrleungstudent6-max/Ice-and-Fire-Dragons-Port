package com.github.alexthe666.iceandfire.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * The level of an enchantment on a stack.
 */
public final class EnchantmentLevels {

    private EnchantmentLevels() {
    }

    public static int get(Level level, Enchantment enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    public static boolean has(Level level, Enchantment enchantment, ItemStack stack) {
        return get(level, enchantment, stack) > 0;
    }
}
