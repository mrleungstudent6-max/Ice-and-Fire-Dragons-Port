package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BannerPattern;

/** The patterns themselves are defined in data/iceandfire/banner_pattern (data-driven registry since 1.21) */
public class IafBannerPatterns {
    public static final ResourceKey<BannerPattern> PATTERN_FIRE = create("fire");
    public static final ResourceKey<BannerPattern> PATTERN_ICE = create("ice");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING = create("lightning");
    public static final ResourceKey<BannerPattern> PATTERN_FIRE_HEAD = create("fire_head");
    public static final ResourceKey<BannerPattern> PATTERN_ICE_HEAD = create("ice_head");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING_HEAD = create("lightning_head");
    public static final ResourceKey<BannerPattern> PATTERN_AMPHITHERE = create("amphithere");
    public static final ResourceKey<BannerPattern> PATTERN_BIRD = create("bird");
    public static final ResourceKey<BannerPattern> PATTERN_EYE = create("eye");
    public static final ResourceKey<BannerPattern> PATTERN_FAE = create("fae");
    public static final ResourceKey<BannerPattern> PATTERN_FEATHER = create("feather");
    public static final ResourceKey<BannerPattern> PATTERN_GORGON = create("gorgon");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOCAMPUS = create("hippocampus");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOGRYPH_HEAD = create("hippogryph_head");
    public static final ResourceKey<BannerPattern> PATTERN_MERMAID = create("mermaid");
    public static final ResourceKey<BannerPattern> PATTERN_SEA_SERPENT = create("sea_serpent");
    public static final ResourceKey<BannerPattern> PATTERN_TROLL = create("troll");
    public static final ResourceKey<BannerPattern> PATTERN_WEEZER = create("weezer");
    public static final ResourceKey<BannerPattern> PATTERN_DREAD = create("dread");

    private static ResourceKey<BannerPattern> create(final String name) {
        return ResourceKey.create(Registries.BANNER_PATTERN, ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, name));
    }
}
