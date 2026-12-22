package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The durability bar asks the stack for its durability, as in Forge */
@Mixin(Item.class)
public abstract class ItemMixin {
    @WrapOperation(method = {"getBarWidth", "getBarColor"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Item;maxDamage:I"))
    private int iceandfire$maxDamage(Item item, Operation<Integer> original, @Local(argsOnly = true) ItemStack stack) {
        return item instanceof IForgeItem ? stack.getMaxDamage() : original.call(item);
    }
}
