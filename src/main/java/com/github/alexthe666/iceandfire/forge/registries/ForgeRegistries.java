package com.github.alexthe666.iceandfire.forge.registries;

import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class ForgeRegistries {
    public static final IForgeRegistry<Block> BLOCKS = new IForgeRegistry<>(Registry.BLOCK);
    public static final IForgeRegistry<Item> ITEMS = new IForgeRegistry<>(Registry.ITEM);
    public static final IForgeRegistry<MobEffect> MOB_EFFECTS = new IForgeRegistry<>(Registry.MOB_EFFECT);
    public static final IForgeRegistry<SoundEvent> SOUND_EVENTS = new IForgeRegistry<>(Registry.SOUND_EVENT);
    public static final IForgeRegistry<Potion> POTIONS = new IForgeRegistry<>(Registry.POTION);
    public static final IForgeRegistry<Enchantment> ENCHANTMENTS = new IForgeRegistry<>(Registry.ENCHANTMENT);
    public static final IForgeRegistry<EntityType<?>> ENTITY_TYPES = new IForgeRegistry<>(Registry.ENTITY_TYPE);
    public static final IForgeRegistry<BlockEntityType<?>> BLOCK_ENTITY_TYPES = new IForgeRegistry<>(Registry.BLOCK_ENTITY_TYPE);
    public static final IForgeRegistry<MenuType<?>> MENU_TYPES = new IForgeRegistry<>(Registry.MENU);
    public static final IForgeRegistry<RecipeType<?>> RECIPE_TYPES = new IForgeRegistry<>(Registry.RECIPE_TYPE);
    public static final IForgeRegistry<RecipeSerializer<?>> RECIPE_SERIALIZERS = new IForgeRegistry<>(Registry.RECIPE_SERIALIZER);
    public static final IForgeRegistry<Attribute> ATTRIBUTES = new IForgeRegistry<>(Registry.ATTRIBUTE);
    public static final IForgeRegistry<VillagerProfession> VILLAGER_PROFESSIONS = new IForgeRegistry<>(Registry.VILLAGER_PROFESSION);
    public static final IForgeRegistry<PoiType> POI_TYPES = new IForgeRegistry<>(Registry.POINT_OF_INTEREST_TYPE);
    public static final IForgeRegistry<Feature<?>> FEATURES = new IForgeRegistry<>(Registry.FEATURE);

    private ForgeRegistries() {
    }
}
