package paulevs.edenring.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;

import java.util.List;

/** The blocks with holes in their textures. 26.x sees that by itself */
@SuppressWarnings("removal")
public final class EdenRenderLayers {
	private static final List<String> CUTOUT = List.of(
		"alaespes", "aquatus_roots", "aquatus_sapling", "auritis_composter", "auritis_ladder", "auritis_leaves", "auritis_sapling", "balloon_mushroom_block",
		"balloon_mushroom_branch", "balloon_mushroom_composter", "balloon_mushroom_door", "balloon_mushroom_hymenophore", "balloon_mushroom_ladder",
		"balloon_mushroom_small", "balloon_mushroom_stem", "balloon_mushroom_trapdoor", "brain_tree_composter", "brain_tree_door", "brain_tree_ladder",
		"brain_tree_trapdoor", "copper_grass", "eden_grass", "eden_moss", "eden_vine", "gold_grass", "golden_grass", "gravilite_shards", "iron_grass",
		"limphium", "limphium_sapling", "lonlix", "mycotic_grass", "mycotic_lantern_black", "mycotic_lantern_blue", "mycotic_lantern_brown",
		"mycotic_lantern_cyan", "mycotic_lantern_gray", "mycotic_lantern_green", "mycotic_lantern_light_blue", "mycotic_lantern_light_gray",
		"mycotic_lantern_lime", "mycotic_lantern_magenta", "mycotic_lantern_orange", "mycotic_lantern_pink", "mycotic_lantern_purple", "mycotic_lantern_red",
		"mycotic_lantern_white", "mycotic_lantern_yellow", "parignum", "portal_block", "pulse_tree", "pulse_tree_composter", "pulse_tree_door",
		"pulse_tree_ladder", "pulse_tree_sapling", "pulse_tree_trapdoor", "symbiotic_mold", "symbiotic_mold_emissive", "tall_balloon_mushroom",
		"tall_copper_grass", "tall_gold_grass", "tall_iron_grass", "tall_mycotic_grass", "violum"
	);

	private EdenRenderLayers() {}

	public static void init() {
		for (String name : CUTOUT) ItemBlockRenderTypes.setRenderLayer(BuiltInRegistries.BLOCK.get(EdenRing.makeID(name)), RenderType.cutout());
		ItemBlockRenderTypes.setRenderLayer(EdenBlocks.VOLVOX_BLOCK, RenderType.translucent());
	}
}
