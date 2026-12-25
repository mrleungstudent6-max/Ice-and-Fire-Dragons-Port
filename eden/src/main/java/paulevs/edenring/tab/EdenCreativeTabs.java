package paulevs.edenring.tab;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

public class EdenCreativeTabs {
	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EdenRing.makeID("edenring"), FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.edenring.edenring"))
			.icon(() -> new ItemStack(EdenBlocks.EDEN_MOSS))
			.displayItems((parameters, output) -> EdenItems.getModItems().forEach(output::accept))
			.build());
	}
}
