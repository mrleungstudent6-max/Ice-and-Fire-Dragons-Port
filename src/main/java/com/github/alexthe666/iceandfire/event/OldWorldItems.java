package com.github.alexthe666.iceandfire.event;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.Map;

/**
 * The author's first releases for Minecraft 1.18.2 had a copper and an amethyst of their own; the later code, which this port
 * follows, uses those of Minecraft. Without this they would vanish from the worlds played with these releases.
 */
public final class OldWorldItems {
    private static final Map<String, Block> BLOCKS = Map.of(
        "copper_ore", Blocks.COPPER_ORE,
        "copper_block", Blocks.COPPER_BLOCK,
        "amythest_ore", Blocks.AMETHYST_BLOCK,
        "amythest_block", Blocks.AMETHYST_BLOCK);
    private static final Map<String, Item> ITEMS = Map.of(
        "copper_ore", Items.COPPER_ORE,
        "copper_block", Items.COPPER_BLOCK,
        "copper_ingot", Items.COPPER_INGOT,
        "amythest_ore", Items.AMETHYST_BLOCK,
        "amythest_block", Items.AMETHYST_BLOCK,
        "amythest_gem", Items.AMETHYST_SHARD);

    private OldWorldItems() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addGenericListener(Block.class, (RegistryEvent.MissingMappings<Block> event) -> replace(event, BLOCKS));
        forgeBus.addGenericListener(Item.class, (RegistryEvent.MissingMappings<Item> event) -> replace(event, ITEMS));
    }

    private static <T extends IForgeRegistryEntry<T>> void replace(RegistryEvent.MissingMappings<T> event, Map<String, T> replacements) {
        for (RegistryEvent.MissingMappings.Mapping<T> mapping : event.getAllMappings()) {
            T replacement = mapping.key.getNamespace().equals(IceAndFire.MODID) ? replacements.get(mapping.key.getPath()) : null;
            if (replacement != null) mapping.remap(replacement);
        }
    }
}
