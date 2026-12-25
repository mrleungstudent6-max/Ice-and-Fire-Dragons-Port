package paulevs.edenring.lib;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ShearsItem;

/** What a tool does to a drop */
public final class Drops {
	private Drops() {}

	public static boolean silk(ItemInstance tool) {
		if (tool == null) return false;
		ItemEnchantments enchantments = tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		for (Holder<Enchantment> enchantment : enchantments.keySet()) {
			if (enchantment.is(Enchantments.SILK_TOUCH) && enchantments.getLevel(enchantment) > 0) return true;
		}
		return false;
	}

	public static boolean shears(ItemInstance tool) {
		return tool != null && tool.typeHolder().value() instanceof ShearsItem;
	}

	public static boolean shearsOrSilk(ItemInstance tool) {
		return shears(tool) || silk(tool);
	}
}
