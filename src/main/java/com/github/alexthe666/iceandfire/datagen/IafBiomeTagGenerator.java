package com.github.alexthe666.iceandfire.datagen;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class IafBiomeTagGenerator {
    /** Tags of later versions of the game; the mod brings them along */
    public static final TagKey<Biome> IS_OVERWORLD = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation("is_overworld"));
    public static final TagKey<Biome> IS_SAVANNA = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation("is_savanna"));
    /** forge:is_mountain of later versions of Forge; the mod brings it along, too */
    public static final TagKey<Biome> IS_MOUNTAIN = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation("forge", "is_mountain"));
    public static final TagKey<Biome> HAS_GORGON_TEMPLE = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation(IceAndFire.MODID, "has_structure/gorgon_temple"));
    public static final TagKey<Biome> HAS_MAUSOLEUM = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation(IceAndFire.MODID, "has_structure/mausoleum"));
    public static final TagKey<Biome> HAS_GRAVEYARD = TagKey.create(net.minecraft.core.Registry.BIOME_REGISTRY, new ResourceLocation(IceAndFire.MODID, "has_structure/graveyard"));

}
