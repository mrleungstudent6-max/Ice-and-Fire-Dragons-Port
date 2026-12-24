package com.github.alexthe666.iceandfire.forge.common;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public record ForgeTier(int getLevel, int getUses, float getSpeed, float getAttackDamageBonus, int getEnchantmentValue,
                        Supplier<Ingredient> repairIngredient) implements Tier {
    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }
}
