package com.github.alexthe666.iceandfire.forge.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/** What the mod asks of Forge's tool actions */
public final class ToolActions {
    private ToolActions() {
    }

    /** SHIELD_BLOCK: anything that blocks as a shield does, shields of other mods included */
    public static boolean isShield(ItemStack stack) {
        return !stack.isEmpty() && stack.getUseAnimation() == UseAnim.BLOCK;
    }
}
