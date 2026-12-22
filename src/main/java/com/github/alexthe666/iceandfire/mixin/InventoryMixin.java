package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.core.NonNullList;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The armor tick of the mod's armor */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow
    @Final
    public NonNullList<ItemStack> armor;

    @Shadow
    @Final
    public Player player;

    @Inject(method = "tick", at = @At("TAIL"))
    private void iceandfire$armorTick(CallbackInfo ci) {
        for (ItemStack stack : this.armor) {
            if (stack.getItem() instanceof IForgeItem item) {
                item.onArmorTick(stack, this.player.level(), this.player);
            }
        }
    }
}
