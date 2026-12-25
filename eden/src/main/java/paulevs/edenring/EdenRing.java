package paulevs.edenring;

import paulevs.edenring.lib.CountedSmelting;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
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
import paulevs.edenring.wood.WoodSet;
import paulevs.edenring.world.EdenPortal;
import paulevs.edenring.world.generator.EdenBiomeSource;
import paulevs.edenring.world.generator.EdenTerrain;
import paulevs.edenring.world.generator.GeneratorOptions;

import java.util.Set;

public class EdenRing implements ModInitializer {
	public static final String MOD_ID = "edenring";
	public static final Logger LOGGER = LoggerFactory.getLogger("Eden Ring");
	public static final ResourceKey<Level> EDEN_RING_KEY = ResourceKey.create(Registries.DIMENSION, makeID(MOD_ID));

	private static final Set<String> GUIDE_BOOK_CHESTS = Set.of(
		"chests/end_city_treasure", "chests/buried_treasure", "chests/desert_pyramid", "chests/jungle_temple",
		"chests/pillager_outpost", "chests/shipwreck_treasure", "chests/simple_dungeon"
	);

	@Override
	public void onInitialize() {
		if (!ModParts.EDEN_RING) return;
		PartData.add("eden_ring", "Eden Ring");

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

		Registry.register(BuiltInRegistries.BIOME_SOURCE, makeID("biome_source"), EdenBiomeSource.CODEC);
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, makeID("terrain"), EdenTerrain.CODEC);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, makeID("smelting"), new CountedSmelting());
		EdenPortal.init();
		UseBlockCallback.EVENT.register(WoodSet::strip);

		LootTableEvents.MODIFY.register((resources, tables, id, table, source) -> {
			if (id.getNamespace().equals("minecraft") && GUIDE_BOOK_CHESTS.contains(id.getPath())) {
				table.withPool(LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.4F)).add(LootItem.lootTableItem(EdenItems.GUIDE_BOOK)));
			}
		});
	}

	public static ResourceLocation makeID(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
