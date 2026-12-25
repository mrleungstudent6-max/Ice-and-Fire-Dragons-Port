package paulevs.edenring.lib;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ShearsItem;

/** What a tool does to a drop */
public final class Drops {
	private Drops() {}

	public static boolean silk(ItemStack tool) {
		if (tool == null) return false;
		return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0;
	}

	public static boolean shears(ItemStack tool) {
		return tool != null && tool.getItem() instanceof ShearsItem;
	}

	public static boolean shearsOrSilk(ItemStack tool) {
		return shears(tool) || silk(tool);
	}
}
