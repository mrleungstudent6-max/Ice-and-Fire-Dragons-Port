package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The durability of the mod's tools and armor, which the config can change */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void iceandfire$maxDamage(CallbackInfoReturnable<Integer> cir) {
        if (this.getItem() instanceof IForgeItem item) {
            int maxDamage = item.getMaxDamage((ItemStack) (Object) this);
            if (maxDamage != -1) {
                cir.setReturnValue(maxDamage);
            }
        }
    }
}
