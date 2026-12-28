package paulevs.edenring;

import paulevs.edenring.lib.P;
import paulevs.edenring.lib.CountedSmelting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import paulevs.edenring.config.Configs;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.registries.EdenBlockEntities;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenFeatures;
import paulevs.edenring.registries.EdenItems;
import paulevs.edenring.registries.EdenParticles;
import paulevs.edenring.registries.EdenSounds;
import paulevs.edenring.tab.EdenCreativeTabs;
import paulevs.edenring.world.EdenPortal;
import paulevs.edenring.world.generator.EdenBiomeSource;
import paulevs.edenring.world.generator.EdenTerrain;
import paulevs.edenring.world.generator.GeneratorOptions;

import java.util.Set;

public class EdenRing {
	public static final String MOD_ID = "edenring";
	public static final Logger LOGGER = LoggerFactory.getLogger("Eden Ring");
	public static final ResourceKey<Level> EDEN_RING_KEY = ResourceKey.create(Registries.DIMENSION, makeID(MOD_ID));

	private static final Set<String> GUIDE_BOOK_CHESTS = Set.of(
		"chests/end_city_treasure", "chests/buried_treasure", "chests/desert_pyramid", "chests/jungle_temple",
		"chests/pillager_outpost", "chests/shipwreck_treasure", "chests/simple_dungeon"
	);

	/** Every registry is open */
	public static void init() {

		GeneratorOptions.init();
		EdenSounds.init();
		EdenBlocks.init();
		EdenBlockEntities.init();
		EdenPaintings.init();
		EdenEntities.init();
		EdenItems.init();
		EdenFeatures.register();
		EdenCreativeTabs.register();
		EdenParticles.ensureStaticallyLoadedServerside();
		Configs.saveConfigs();

		P.add(BuiltInRegistries.BIOME_SOURCE, makeID("biome_source"), EdenBiomeSource.CODEC);
		P.add(BuiltInRegistries.DENSITY_FUNCTION_TYPE, makeID("terrain"), EdenTerrain.CODEC);
		P.add(BuiltInRegistries.RECIPE_SERIALIZER, makeID("smelting"), new CountedSmelting());
		EdenPortal.init();

	}

	/** The guide book in chests of the game; null: not in this one */
	public static LootPool.Builder guideBooks(ResourceLocation table) {
		if (!table.getNamespace().equals("minecraft") || !GUIDE_BOOK_CHESTS.contains(table.getPath())) return null;
		return LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.4F)).add(LootItem.lootTableItem(EdenItems.GUIDE_BOOK));
	}

	public static ResourceLocation makeID(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
