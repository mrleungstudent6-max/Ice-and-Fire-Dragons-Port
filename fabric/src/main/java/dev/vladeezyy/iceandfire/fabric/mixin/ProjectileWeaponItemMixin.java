package dev.vladeezyy.iceandfire.fabric.mixin;

import com.github.alexthe666.iceandfire.item.ItemDragonArrow;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge's ArrowItem#isInfinite: dragonbone arrows are not used up with Infinity (vanilla's Infinity takes only plain arrows) */
@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {
    @ModifyReturnValue(method = "hasInfiniteArrows", at = @At("RETURN"))
    private static boolean iceandfire$infiniteArrow(boolean original, ItemStack weapon, ItemStack ammo, boolean creative) {
        return original || ammo.getItem().getClass() == ItemDragonArrow.class && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY, weapon) > 0;
    }
}
