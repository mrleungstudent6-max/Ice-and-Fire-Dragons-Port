package com.github.alexthe666.iceandfire.forge.common.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Forge's biome builder, filled through Fabric's biome modification API. */
public final class ModifiableBiomeInfo {
    private ModifiableBiomeInfo() {
    }

    public static final class BiomeInfo {
        private BiomeInfo() {
        }

        public record Builder(BiomeModificationContext context) {
            public GenerationSettings getGenerationSettings() {
                return new GenerationSettings(this.context.getGenerationSettings());
            }

            public SpawnSettings getMobSpawnSettings() {
                return new SpawnSettings(this.context.getSpawnSettings());
            }
        }

        public record GenerationSettings(BiomeModificationContext.GenerationSettingsContext context) {
            public void addFeature(GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
                this.context.addFeature(step, feature);
            }

            public void addFeature(GenerationStep.Decoration step, Holder<PlacedFeature> feature) {
                this.context.addFeature(step, feature.unwrapKey().orElseThrow());
            }
        }

        public record SpawnSettings(BiomeModificationContext.SpawnSettingsContext context) {
            public void addSpawn(MobCategory category, MobSpawnSettings.SpawnerData spawner) {
                this.context.addSpawn(category, spawner);
            }
        }
    }
}
