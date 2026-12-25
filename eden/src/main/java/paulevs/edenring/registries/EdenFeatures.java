package paulevs.edenring.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.SixSidePlant;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.world.features.basic.*;
import paulevs.edenring.world.features.plants.*;
import paulevs.edenring.world.features.terrain.*;
import paulevs.edenring.world.features.trees.*;

// Where and how often they generate: data/edenring/worldgen/placed_feature, and the biomes
public class EdenFeatures {

	public static final EdenFeature MOSS_LAYER = register("moss_layer", new ScatterFeature(Blocks.MOSS_CARPET));
	public static final EdenFeature EDEN_MOSS_LAYER = register("eden_moss_layer", new ScatterFeature(EdenBlocks.EDEN_MOSS));

	public static final EdenFeature MOSS_FLOOR = register("moss_floor", new FloorScatterFeature(Blocks.MOSS_BLOCK, EdenBlocks.EDEN_GRASS_BLOCK, Blocks.DIRT));
	public static final EdenFeature COBBLE_FLOOR = register("cobble_floor", new FloorScatterFeature(Blocks.MOSSY_COBBLESTONE, EdenBlocks.EDEN_GRASS_BLOCK, Blocks.DIRT));
	public static final EdenFeature GRASS_FLOOR = register("grass_floor", new FloorScatterFeature(EdenBlocks.EDEN_GRASS_BLOCK, true, EdenBlocks.EDEN_MYCELIUM, Blocks.SAND));
	public static final EdenFeature GRAVEL_FLOOR = register("gravel_floor", new FloorScatterFeature(Blocks.GRAVEL, Blocks.SAND));

	public static final EdenFeature STONE_PILLAR = register("stone_pillar", new StonePillar());

	public static final EdenFeature SLATE_LAYER = register("slate_layer", new StoneLayer(Blocks.DEEPSLATE));
	public static final EdenFeature CALCITE_LAYER = register("calcite_layer", new StoneLayer(Blocks.CALCITE));
	public static final EdenFeature TUFF_LAYER = register("tuff_layer", new StoneLayer(Blocks.TUFF));

	public static final EdenFeature ORE_MOSSY_COBBLE = register("ore_mossy_cobble", new DepthScatterFeature(Blocks.MOSSY_COBBLESTONE, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature ORE_COBBLE = register("ore_cobble", new DepthScatterFeature(Blocks.COBBLESTONE, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature ORE_COAL = register("ore_coal", new DepthScatterFeature(Blocks.COAL_ORE, 20, 5, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature ORE_IRON = register("ore_iron", new DepthScatterFeature(Blocks.IRON_ORE, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature ORE_COPPER = register("ore_copper", new DepthScatterFeature(Blocks.COPPER_ORE, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature ORE_GOLD = register("ore_gold", new DepthScatterFeature(Blocks.GOLD_ORE, 8, 2, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));

	public static final EdenFeature LAYERED_IRON = register("layered_iron", new LayeredBulbFeature(new Block[] { Blocks.RAW_IRON_BLOCK, Blocks.IRON_ORE }, 32, 6, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature LAYERED_COPPER = register("layered_copper", new LayeredBulbFeature(new Block[] { Blocks.RAW_COPPER_BLOCK, Blocks.COPPER_ORE }, 32, 6, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
	public static final EdenFeature LAYERED_GOLD = register("layered_gold", new LayeredBulbFeature(new Block[] { Blocks.RAW_GOLD_BLOCK, Blocks.GOLD_ORE }, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));

	public static final EdenFeature MYCOTIC_GRASS = register("mycotic_grass", new ScatterFeature(EdenBlocks.MYCOTIC_GRASS));
	public static final EdenFeature GOLDEN_GRASS = register("golden_grass", new ScatterFeature(EdenBlocks.GOLDEN_GRASS));
	public static final EdenFeature BALLOON_MUSHROOM_SMALL = register("balloon_mushroom_small", new ScatterFeature(EdenBlocks.BALLOON_MUSHROOM_SMALL));
	public static final EdenFeature COPPER_GRASS = register("copper_grass", new ScatterFeature(EdenBlocks.COPPER_GRASS));
	public static final EdenFeature IRON_GRASS = register("iron_grass", new ScatterFeature(EdenBlocks.IRON_GRASS));
	public static final EdenFeature GOLD_GRASS = register("gold_grass", new ScatterFeature(EdenBlocks.GOLD_GRASS));
	public static final EdenFeature LONLIX = register("lonlix", new ScatterFeature(EdenBlocks.LONLIX));
	public static final EdenFeature ALAESPES = register("alaespes_patch", new DoubleScatterFeature(EdenBlocks.ALAESPES, 5));

	public static final EdenFeature VIOLUM_DENSE = register("violum_dense", new DoubleScatterFeature(EdenBlocks.VIOLUM));
	public static final EdenFeature VIOLUM_RARE = register("violum_rare", new DoubleScatterFeature(EdenBlocks.VIOLUM));
	public static final EdenFeature TALL_MYCOTIC_GRASS = register("tall_mycotic_grass", new DoubleScatterFeature(EdenBlocks.TALL_MYCOTIC_GRASS, 8));
	public static final EdenFeature LIMPHIUM = register("limphium", new LimphiumFeature());
	public static final EdenFeature TALL_COPPER_GRASS = register("tall_copper_grass", new DoubleScatterFeature(EdenBlocks.TALL_COPPER_GRASS, 6));
	public static final EdenFeature TALL_IRON_GRASS = register("tall_iron_grass", new DoubleScatterFeature(EdenBlocks.TALL_IRON_GRASS, 6));
	public static final EdenFeature TALL_GOLD_GRASS = register("tall_gold_grass", new DoubleScatterFeature(EdenBlocks.TALL_GOLD_GRASS, 6));

	public static final EdenFeature BALLOON_MUSHROOM_TREE = register("balloon_mushroom_tree", new BalloonMushroomTreeFeature());
	public static final EdenFeature OLD_BALLOON_MUSHROOM_TREE = register("old_balloon_mushroom_tree", new OldBalloonMushroomTreeFeature());
	public static final EdenFeature AURITIS_TREE = register("auritis_tree", new AuritisTreeFeature());
	public static final EdenFeature PULSE_TREE = register("pulse_tree", new PulseTreeFeature());
	public static final EdenFeature BRAIN_TREE = register("brain_tree", new BrainTreeFeature());
	public static final EdenFeature AQUATUS = register("aquatus", new AquatusFeature());
	public static final EdenFeature VOLVOX = register("volvox", new VolvoxFeature());
	public static final EdenFeature GRAVILITE_DEBRIS = register("gravilite_debris", new GraviliteDebrisFeature());
	public static final EdenFeature EDEN_VINE = register("eden_vine", new VineFeature());
	public static final EdenFeature ROOTS = register("roots", new RootsFeature());

	public static final EdenFeature PARIGNUM = register("parignum", new SixSideScatter((SixSidePlant) EdenBlocks.PARIGNUM));
	public static final EdenFeature TALL_BALLOON_MUSHROOM = register("tall_balloon_mushroom", new TallMushroomFeature());
	public static final EdenFeature GRAVILITE_CRYSTAL = register("gravilite_crystal", new GraviliteCrystalFeature());
	public static final EdenFeature SMALL_ISLAND = register("small_island", new SmallIslandFeature());

	private static EdenFeature register(String name, EdenFeature feature) {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, EdenRing.makeID(name), feature.codec());
		return feature;
	}

	/** Places a feature in the world of a running game (saplings, portal islands) */
	public static boolean placeInWorld(Feature feature, WorldGenLevel level, BlockPos pos, RandomSource random) {
		return feature.place(level, level.getLevel().getChunkSource().getGenerator(), random, pos);
	}

	public static void register() {}
}
