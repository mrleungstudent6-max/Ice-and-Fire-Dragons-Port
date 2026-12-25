package com.github.alexthe666.iceandfire.recipe;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * What the dragon forge matches recipes against: the input and blood slots and the dragon type of the forge.
 */
public final class DragonForgeInput extends SimpleContainer {
    private final String dragonType;

    public DragonForgeInput(ItemStack input, ItemStack blood, String dragonType) {
        super(input, blood);
        this.dragonType = dragonType;
    }

    public ItemStack input() {
        return this.getItem(0);
    }

    public ItemStack blood() {
        return this.getItem(1);
    }

    public String dragonType() {
        return this.dragonType;
    }
}
