package paulevs.edenring.registries;

import net.fabricmc.fabric.api.registry.FlattenableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.registry.TillableBlockRegistry;
import net.minecraft.world.item.HoeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import com.google.common.collect.Maps;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MaterialColor;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.*;
import paulevs.edenring.lib.BaseBlock;
import paulevs.edenring.lib.FeatureSaplingBlock;
import paulevs.edenring.lib.P;
import paulevs.edenring.wood.WoodSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class EdenBlocks {
	public static final Block EDEN_GRASS_BLOCK = register(
			"eden_grass",
			() -> new EdenGrassBlock());
	public static final Block EDEN_MYCELIUM = register("eden_mycelium",
			() -> new TexturedTerrainBlock());
	public static final Block MOSSY_STONE = register("mossy_stone", () -> new MossyStoneBlock());

	public static final Block AURITIS_SAPLING = register(
			"auritis_sapling",
			() -> new AuritisSaplingBlock()
	);

	public static final Block AURITIS_LEAVES = register(
			"auritis_leaves",
			() -> new AuritisLeavesBlock()
	);

	public static final WoodSet AURITIS_MATERIAL = new WoodSet("auritis", MaterialColor.COLOR_BROWN, MaterialColor.GOLD, false);
	
	public static final Block BALLOON_MUSHROOM_SMALL = register("balloon_mushroom_small", () -> new BalloonMushroomSmallBlock());
	public static final Block BALLOON_MUSHROOM_BLOCK = register("balloon_mushroom_block", () -> new BalloonMushroomBlock());
	public static final Block BALLOON_MUSHROOM_STEM = register("balloon_mushroom_stem", () -> new BalloonMushroomStemBlock());
	public static final Block BALLOON_MUSHROOM_BRANCH = register("balloon_mushroom_branch", () -> new BranchBlock(BALLOON_MUSHROOM_STEM));
	public static final WoodSet BALLOON_MUSHROOM_MATERIAL = new WoodSet("balloon_mushroom", MaterialColor.COLOR_PURPLE, MaterialColor.COLOR_PURPLE, false);
	public static final Block BALLOON_MUSHROOM_HYMENOPHORE = register("balloon_mushroom_hymenophore", () -> new ShadedVineBlock());
	public static final Map<DyeColor, Block> MYCOTIC_LANTERN_COLORED = Maps.newEnumMap(DyeColor.class);
	public static final Map<DyeColor, Block> BALLOON_MUSHROOM_SPOROCARP_COLORED = Maps.newEnumMap(DyeColor.class);
	
	static {
		for (int i = 0; i < 16; i++) {
			DyeColor color = DyeColor.byId(i);
			Block lantern = register("mycotic_lantern_" + color.getName(), () -> new MycoticLanternBlock());
			MYCOTIC_LANTERN_COLORED.put(color, lantern);
		}
		
		for (int i = 0; i < 16; i++) {
			DyeColor color = DyeColor.byId(i);
			Block lantern = register(
				"balloon_mushroom_sporocarp_" + color.getName(),
				() -> new BaseBlock(P.copy(Blocks.MUSHROOM_STEM).sound(SoundType.WOOL))
			);
			BALLOON_MUSHROOM_SPOROCARP_COLORED.put(color, lantern);
		}
	}
	// Pulse Tree //
	public static final Block PULSE_TREE_SAPLING = register("pulse_tree_sapling", () -> new FeatureSaplingBlock((level, pos, state, rnd) -> EdenFeatures.placeInWorld(EdenFeatures.PULSE_TREE, level, pos, rnd)));
	public static final Block PULSE_TREE = register("pulse_tree", () -> new PulseTreeBlock());
	public static final WoodSet PULSE_TREE_MATERIAL = new WoodSet("pulse_tree", MaterialColor.COLOR_CYAN, MaterialColor.COLOR_CYAN, false);
	// Brain Tree //
	public static final Block BRAIN_TREE_BLOCK_IRON = register("brain_tree_block_iron", () -> new BrainTreeBlock(MaterialColor.COLOR_LIGHT_GRAY));
	public static final Block BRAIN_TREE_BLOCK_COPPER = register("brain_tree_block_copper", () -> new BrainTreeBlock(MaterialColor.COLOR_ORANGE));
	public static final Block BRAIN_TREE_BLOCK_GOLD = register("brain_tree_block_gold", () -> new BrainTreeBlock(MaterialColor.GOLD));
	public static final WoodSet BRAIN_TREE_MATERIAL = new WoodSet("brain_tree", MaterialColor.COLOR_LIGHT_GRAY, MaterialColor.COLOR_LIGHT_GRAY, true);
	public static final Block COPPER_FRAMED_BRAIN_TREE_LOG = register("copper_framed_brain_tree_log", () -> new BrainTreeLogBlock());
	public static final Block IRON_FRAMED_BRAIN_TREE_LOG = register("iron_framed_brain_tree_log", () -> new BrainTreeLogBlock());
	public static final Block GOLD_FRAMED_BRAIN_TREE_LOG = register("gold_framed_brain_tree_log", () -> new BrainTreeLogBlock());
	// Volvox //
	public static final Block VOLVOX_BLOCK = register("volvox_block", () -> new VolvoxBlock());
	public static final Block VOLVOX_BLOCK_DENSE = register("volvox_block_dense", () -> new VolvoxBlockDense());
	// Aquatus //
	public static final Block AQUATUS_SAPLING = register("aquatus_sapling", () -> new AquatusSapling());
	public static final Block AQUATUS_BLOCK = register("aquatus_block", () -> new AquatusBlock());
	public static final Block AQUATUS_ROOTS = registerBlockOnly("aquatus_roots", () -> new AquatusRootsBlock());
	// Mosses //
	public static final Block EDEN_MOSS = register("eden_moss", () -> new EdenMossBlock());
	public static final Block PARIGNUM = register("parignum", () -> new Parignum());
	// Grasses //
	public static final Block MYCOTIC_GRASS = register("mycotic_grass", () -> new MycoticGrass());
	public static final Block GOLDEN_GRASS = register("golden_grass", () -> new OverlayPlantBlock(true));
	public static final Block COPPER_GRASS = register("copper_grass", () -> new OverlayPlantBlock(true));
	public static final Block IRON_GRASS = register("iron_grass", () -> new OverlayPlantBlock(true));
	public static final Block GOLD_GRASS = register("gold_grass", () -> new OverlayPlantBlock(true));
	public static final Block TALL_COPPER_GRASS = register("tall_copper_grass", () -> new OverlayDoublePlantBlock());
	public static final Block TALL_IRON_GRASS = register("tall_iron_grass", () -> new OverlayDoublePlantBlock());
	public static final Block TALL_GOLD_GRASS = register("tall_gold_grass", () -> new OverlayDoublePlantBlock());
	// Plants //
	public static final Block LONLIX = register("lonlix", () -> new OverlayPlantBlock(true));
	
	public static final Block VIOLUM = register("violum", () -> new OverlayDoublePlantBlock());
	public static final Block TALL_BALLOON_MUSHROOM = register("tall_balloon_mushroom", () -> new TallBalloonMushroom());
	public static final Block TALL_MYCOTIC_GRASS = register("tall_mycotic_grass", () -> new EdenDoublePlantBlock());
	public static final Block LIMPHIUM_SAPLING = register("limphium_sapling", () -> new LimphiumSapling());
	public static final Block LIMPHIUM = registerBlockOnly("limphium", () -> new LimphiumBlock());
	public static final Block ALAESPES = register("alaespes", () -> new AlaespesBlock());
	
	public static final Block EDEN_VINE = register("eden_vine", () -> new OverlayVineBlock());
	
	public static final Block SYMBIOTIC_MOLD = register("symbiotic_mold", () -> new SymbioticMoldBlock(0));
	public static final Block SYMBIOTIC_MOLD_EMISSIVE = register("symbiotic_mold_emissive", () -> new SymbioticMoldBlock(13));
	
	public static final Block GRAVILITE_BLOCK = register("gravilite_block", () -> new GraviliteBlock());
	public static final Block GRAVILITE_SHARDS = register("gravilite_shards", () -> new GraviliteShardsBlock());
	public static final Block GRAVILITE_LAMP = register("gravilite_lamp", () -> new GraviliteLampBlock());
	public static final Block GRAVILITE_LANTERN = register("gravilite_lantern", () -> new GraviliteLanternBlock());
	public static final Block GRAVILITE_LANTERN_TALL = register("gravilite_lantern_tall", () -> new GraviliteTallLanternBlock());
	
	public static final Block GRAVITY_COMPRESSOR = register("gravity_compressor", () -> new GravityCompressorBlock());
	
	public static final Block PORTAL_BLOCK = registerBlockOnly("portal_block", () -> new EdenPortalBlock());
	public static final Block PORTAL_CENTER = registerBlockOnly("portal_center", () -> new EdenPortalCenterBlock());
	public static final Block ASTRALLIUM_ORE = register("astrallium_ore", () -> new AstralliumOreBlock());

	private static final TagKey<Item> NO_FUEL = TagKey.create(Registries.ITEM, EdenRing.makeID("no_fuel"));

	public static void init() {
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		List<Block> flammable = new ArrayList<>(List.of(AURITIS_LEAVES, BALLOON_MUSHROOM_BLOCK, BALLOON_MUSHROOM_STEM, BALLOON_MUSHROOM_BRANCH,
			PULSE_TREE, VOLVOX_BLOCK_DENSE, AQUATUS_BLOCK, PARIGNUM));
		flammable.addAll(MYCOTIC_LANTERN_COLORED.values());
		flammable.addAll(BALLOON_MUSHROOM_SPOROCARP_COLORED.values());
		flammable.forEach(block -> fire.add(block, 5, 5));
		FuelRegistry.INSTANCE.add(AURITIS_SAPLING, 100);
		// fuel by their tags, which the original does not have: they do not burn there
		FuelRegistry.INSTANCE.remove(NO_FUEL);
		for (Block block : List.of(EDEN_GRASS_BLOCK, EDEN_MYCELIUM)) {
			FlattenableBlockRegistry.register(block, Blocks.DIRT_PATH.defaultBlockState());
			TillableBlockRegistry.register(block, HoeItem::onlyIfAirAbove, Blocks.FARMLAND.defaultBlockState());
		}
		for (WoodSet set : List.of(AURITIS_MATERIAL, BALLOON_MUSHROOM_MATERIAL, PULSE_TREE_MATERIAL, BRAIN_TREE_MATERIAL)) {
			set.init();
			support(BlockEntityType.BARREL, set, "barrel");
			support(BlockEntityType.SIGN, set, "sign", "wall_sign");
			support(BlockEntityType.HANGING_SIGN, set, "hanging_sign", "wall_hanging_sign");
		}
	}

	/** The block entities of the game for the blocks of a wood */
	private static void support(BlockEntityType<?> type, WoodSet set, String... names) {
		java.util.Set<Block> blocks = new java.util.HashSet<>(type.validBlocks);
		for (String name : names) blocks.add(set.getBlock(name));
		type.validBlocks = java.util.Set.copyOf(blocks);
	}

	private static final class Early {
		// not a field of EdenBlocks: the blocks above are made before a field below them exists
		private static final List<Block> ALL = new ArrayList<>();
		/** Compostable with a chance of 10% */
		private static final java.util.Set<String> COMPOST = java.util.Set.of("mossy_stone", "auritis_sapling", "balloon_mushroom_small", "balloon_mushroom_hymenophore",
			"pulse_tree_sapling", "aquatus_sapling", "eden_moss", "parignum", "mycotic_grass", "golden_grass", "copper_grass", "iron_grass", "gold_grass",
			"tall_copper_grass", "tall_iron_grass", "tall_gold_grass", "lonlix", "violum", "tall_balloon_mushroom", "tall_mycotic_grass", "limphium_sapling",
			"alaespes", "eden_vine", "symbiotic_mold", "symbiotic_mold_emissive");
	}

	public static List<Block> getModBlocks() {
		return Early.ALL;
	}

	public static <T extends Block> T registerBlockOnly(String name, Supplier<T> factory) {
		T block = P.register(EdenRing.makeID(name), factory);
		Early.ALL.add(block);
		return block;
	}

	public static <T extends Block> T register(String name, Supplier<T> factory) {
		T block = registerBlockOnly(name, factory);
		EdenItems.registerBlockItem(name, block, Early.COMPOST.contains(name));
		return block;
	}
}
