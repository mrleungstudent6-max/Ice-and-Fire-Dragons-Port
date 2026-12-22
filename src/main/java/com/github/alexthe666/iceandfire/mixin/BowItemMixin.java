package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.item.ItemDragonArrow;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Infinity of the vanilla bow with the mod's arrows, and creative players who keep them */
@Mixin(BowItem.class)
public abstract class BowItemMixin {
    @ModifyExpressionValue(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", ordinal = 0))
    private boolean iceandfire$infinite(boolean original, @Local(argsOnly = true) ItemStack bow, @Local(argsOnly = true) LivingEntity shooter, @Local(ordinal = 1) ItemStack arrow) {
        return original || shooter instanceof Player player && BuiltInRegistries.ITEM.getKey(arrow.getItem()).getNamespace().equals(IceAndFire.MODID)
            && (player.getAbilities().instabuild || arrow.getItem() instanceof ItemDragonArrow own && own.isInfinite(arrow, bow, player));
    }
}
