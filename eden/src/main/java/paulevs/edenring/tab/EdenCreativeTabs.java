package paulevs.edenring.tab;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

public class EdenCreativeTabs {
	public static final CreativeModeTab TAB = new CreativeModeTab("edenring.edenring") {
		@Override
		public ItemStack makeIcon() {
			return new ItemStack(EdenBlocks.EDEN_MOSS);
		}

		@Override
		public void fillItemList(NonNullList<ItemStack> stacks) {
			EdenItems.getModItems().forEach(item -> stacks.add(new ItemStack(item)));
		}
	};

	/** Called for the class */
	public static void register() {}
}
