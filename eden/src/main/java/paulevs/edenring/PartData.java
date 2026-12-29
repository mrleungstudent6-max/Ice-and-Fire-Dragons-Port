package paulevs.edenring;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Recipes, tags, world generation… of the two mods are packs inside the jar (resourcepacks/), switched on with their mod */
public final class PartData {
	private PartData() {}

	public static void add(String pack, String title) {
		ModContainer mod = FabricLoader.getInstance().getModContainer("iceandfire").orElseThrow();
		ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("iceandfire", pack), mod, Component.literal(title), PackActivationType.ALWAYS_ENABLED);
		// 64x textures: off until the player switches them on in the resource pack screen
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
			ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("iceandfire", pack + "_64x"), mod, Component.literal(title + " 64x"), PackActivationType.NORMAL);
	}
}
