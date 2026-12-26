package paulevs.edenring.tab;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

public class EdenCreativeTabs {
	public static void register() {
		FabricItemGroup.builder(EdenRing.makeID("edenring"))
			.title(Component.translatable("itemGroup.edenring.edenring"))
			.icon(() -> new ItemStack(EdenBlocks.EDEN_MOSS))
			.displayItems((features, output, operator) -> EdenItems.getModItems().forEach(output::accept))
			.build();
	}
}
