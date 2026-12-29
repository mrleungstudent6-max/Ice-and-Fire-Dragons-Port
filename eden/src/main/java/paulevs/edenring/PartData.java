package paulevs.edenring;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Recipes, tags, world generation… of the two mods are packs inside the jar (resourcepacks/), switched on with their mod */
public final class PartData {
	private PartData() {}

	public static void add(String pack, String title) {
		ModContainer mod = FabricLoader.getInstance().getModContainer("iceandfire").orElseThrow();
		ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath("iceandfire", pack), mod, Component.literal(title), ResourcePackActivationType.ALWAYS_ENABLED);
		// 64x textures: off until the player switches them on in the resource pack screen
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
			ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath("iceandfire", pack + "_64x"), mod, Component.literal(title + " 64x"), ResourcePackActivationType.NORMAL);
	}
}
