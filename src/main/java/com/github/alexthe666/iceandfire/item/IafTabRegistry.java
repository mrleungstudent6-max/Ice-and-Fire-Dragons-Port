package com.github.alexthe666.iceandfire.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import com.github.alexthe666.iceandfire.forge.registries.DeferredRegister;
import com.github.alexthe666.iceandfire.forge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class IafTabRegistry {

    /** Making the tabs is enough: the game has no registry of them yet */
    public static void register() {
    }

    public static final List<Supplier<? extends Block>> TAB_BLOCKS_LIST = new ArrayList<>();
    public static final List<Supplier<? extends Item>> TAB_ITEMS_LIST = new ArrayList<>();
    public static final CreativeModeTab TAB_BLOCKS = FabricItemGroup.builder(new net.minecraft.resources.ResourceLocation(IceAndFire.MODID, "blocks"))
            // Set name of tab to display
            .title(Component.translatable("itemGroup." + IceAndFire.MODID + ".blocks"))
            // Set icon of creative tab
            .icon(() -> new ItemStack(IafBlockRegistry.DRAGON_SCALE_RED.get()))
            // Add default items to tab
            .displayItems((params, output, operator) -> {
                TAB_BLOCKS_LIST.forEach(block -> output.accept(block.get()));
            })
            .build();

    public static final CreativeModeTab TAB_ITEMS = FabricItemGroup.builder(new net.minecraft.resources.ResourceLocation(IceAndFire.MODID, "items"))
            // Set name of tab to display
            .title(Component.translatable("itemGroup." + IceAndFire.MODID + ".items"))
            // Set icon of creative tab
            .icon(() -> new ItemStack(IafItemRegistry.DRAGON_SKULL_FIRE.get()))
            // Add default items to tab
            .displayItems((params, output, operator) -> {
                TAB_ITEMS_LIST.forEach(block -> output.accept(block.get()));
            })
            .build();
}
