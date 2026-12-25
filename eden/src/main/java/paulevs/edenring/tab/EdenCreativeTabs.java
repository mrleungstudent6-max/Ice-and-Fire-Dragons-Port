package paulevs.edenring.tab;

import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

public class EdenCreativeTabs {
	public static final CreativeModeTab TAB = FabricItemGroupBuilder.create(EdenRing.makeID("edenring"))
		.icon(() -> new ItemStack(EdenBlocks.EDEN_MOSS))
		.appendItems(stacks -> EdenItems.getModItems().forEach(item -> stacks.add(new ItemStack(item))))
		.build();

	/** Called for the class */
	public static void register() {}
}
