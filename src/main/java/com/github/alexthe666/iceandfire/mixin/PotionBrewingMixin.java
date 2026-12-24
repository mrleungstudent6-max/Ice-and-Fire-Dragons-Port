package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The mod's brewing recipe: any potion and shiny scales make a potion of water breathing */
@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
    @Unique
    private static boolean iceandfire$isRecipe(ItemStack potion, ItemStack reagent) {
        return potion.is(Items.POTION) && reagent.is(IafItemRegistry.SHINY_SCALES.get());
    }

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private static void iceandfire$isIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(IafItemRegistry.SHINY_SCALES.get())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private static void iceandfire$hasMix(ItemStack potion, ItemStack reagent, CallbackInfoReturnable<Boolean> cir) {
        if (iceandfire$isRecipe(potion, reagent)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private static void iceandfire$mix(ItemStack reagent, ItemStack potion, CallbackInfoReturnable<ItemStack> cir) {
        if (iceandfire$isRecipe(potion, reagent)) {
            cir.setReturnValue(PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER_BREATHING));
        }
    }
}
