package com.github.alexthe666.iceandfire.recipe;

import net.minecraft.world.level.block.entity.BannerPattern;

/** Banner patterns are an enum in this version, which Forge can extend */
public class IafBannerPatterns {
    public static final BannerPattern PATTERN_FIRE = get("fire");
    public static final BannerPattern PATTERN_ICE = get("ice");
    public static final BannerPattern PATTERN_LIGHTNING = get("lightning");
    public static final BannerPattern PATTERN_FIRE_HEAD = get("fire_head");
    public static final BannerPattern PATTERN_ICE_HEAD = get("ice_head");
    public static final BannerPattern PATTERN_LIGHTNING_HEAD = get("lightning_head");
    public static final BannerPattern PATTERN_AMPHITHERE = get("amphithere");
    public static final BannerPattern PATTERN_BIRD = get("bird");
    public static final BannerPattern PATTERN_EYE = get("eye");
    public static final BannerPattern PATTERN_FAE = get("fae");
    public static final BannerPattern PATTERN_FEATHER = get("feather");
    public static final BannerPattern PATTERN_GORGON = get("gorgon");
    public static final BannerPattern PATTERN_HIPPOCAMPUS = get("hippocampus");
    public static final BannerPattern PATTERN_HIPPOGRYPH_HEAD = get("hippogryph_head");
    public static final BannerPattern PATTERN_MERMAID = get("mermaid");
    public static final BannerPattern PATTERN_SEA_SERPENT = get("sea_serpent");
    public static final BannerPattern PATTERN_TROLL = get("troll");
    public static final BannerPattern PATTERN_WEEZER = get("weezer");
    public static final BannerPattern PATTERN_DREAD = get("dread");

    /** The constants are made when the class is loaded */
    public static void init() {
    }

    private static BannerPattern get(String name) {
        String id = "iceandfire_" + name;
        return BannerPattern.create(id.toUpperCase(java.util.Locale.ROOT), id, "iceandfire." + id, true);
    }
}
