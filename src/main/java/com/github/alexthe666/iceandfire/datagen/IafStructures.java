package com.github.alexthe666.iceandfire.datagen;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;

public class IafStructures {
    public static final ResourceKey<ConfiguredStructureFeature<?, ?>> GRAVEYARD = registerKey("graveyard");
    public static final ResourceKey<ConfiguredStructureFeature<?, ?>> MAUSOLEUM = registerKey("mausoleum");
    public static final ResourceKey<ConfiguredStructureFeature<?, ?>> GORGON_TEMPLE = registerKey("gorgon_temple");

    public static ResourceKey<ConfiguredStructureFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, new ResourceLocation(IceAndFire.MODID, name));
    }

}
