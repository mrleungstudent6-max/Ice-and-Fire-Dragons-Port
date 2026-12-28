package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeGenerationSettingsBuilder;
import net.minecraftforge.common.world.MobSpawnSettingsBuilder;
import net.minecraftforge.event.server.ServerAboutToStartEvent;

import java.util.HashMap;

/** Forge has no biome modifiers in this version, and its BiomeLoadingEvent knows no biome tags: features and spawns are added when the server starts, as in the original */
public final class BiomeAdditions {
    private final BiomeGenerationSettingsBuilder generation;
    private final MobSpawnSettingsBuilder spawns;

    private BiomeAdditions(Biome biome) {
        this.generation = new BiomeGenerationSettingsBuilder(biome.getGenerationSettings());
        this.spawns = new MobSpawnSettingsBuilder(biome.getMobSettings());
    }

    public BiomeGenerationSettingsBuilder getGenerationSettings() {
        return generation;
    }

    public MobSpawnSettingsBuilder getMobSpawnSettings() {
        return spawns;
    }

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        var registries = event.getServer().registryAccess();
        HashMap<String, Holder<PlacedFeature>> features = new HashMap<>();
        registries.registryOrThrow(Registry.PLACED_FEATURE_REGISTRY).holders().forEach(feature -> {
            if (feature.key().location().getNamespace().equals("iceandfire")) {
                features.put(feature.key().location().toString(), feature);
            }
        });
        registries.registryOrThrow(Registry.BIOME_REGISTRY).holders().forEach(holder -> {
            Biome biome = holder.value();
            BiomeAdditions additions = new BiomeAdditions(biome);
            IafWorldRegistry.addFeatures(holder, features, additions);
            IafEntityRegistry.addSpawners(holder, additions);
            biome.generationSettings = additions.generation.build();
            biome.mobSettings = additions.spawns.build();
        });
        // the dimensions may have sorted the features of their biomes
        event.getServer().getWorldData().worldGenSettings().dimensions().forEach(dimension -> {
            sortFeatures(dimension.generator().biomeSource);
            sortFeatures(dimension.generator().runtimeBiomeSource);
        });
    }

    private static void sortFeatures(BiomeSource source) {
        source.featuresPerStep = Suppliers.memoize(() -> source.buildFeaturesPerStep(source.possibleBiomes.stream().distinct().toList(), true));
    }
}
