package com.github.alexthe666.iceandfire.fabric;

import com.github.alexthe666.iceandfire.CommonProxy;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.config.ConfigHolder;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.IafVillagerRegistry;
import com.github.alexthe666.iceandfire.entity.props.CapabilityHandler;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforge;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeEntity;
import com.github.alexthe666.iceandfire.forge.common.world.ModifiableBiomeInfo;
import com.github.alexthe666.iceandfire.forge.event.entity.EntityAttributeCreationEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.EntityJoinLevelEvent;
import com.github.alexthe666.iceandfire.forge.event.entity.player.PlayerInteractEvent;
import com.github.alexthe666.iceandfire.forge.event.level.BlockEvent;
import com.github.alexthe666.iceandfire.forge.event.server.ServerAboutToStartEvent;
import com.github.alexthe666.iceandfire.forge.server.ServerLifecycleHooks;
import com.github.alexthe666.iceandfire.inventory.IafContainerRegistry;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.IafTabRegistry;
import com.github.alexthe666.iceandfire.loot.IafLootRegistry;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import com.github.alexthe666.iceandfire.recipe.IafBannerPatterns;
import com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry;
import com.github.alexthe666.iceandfire.recipe.IafRecipeSerializers;
import com.github.alexthe666.iceandfire.world.IafPlacementFilterRegistry;
import com.github.alexthe666.iceandfire.world.IafProcessors;
import com.github.alexthe666.iceandfire.world.IafStructureTypes;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import fuzs.forgeconfigapiport.api.config.v2.ModConfigEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraftforge.fml.config.ModConfig;

import java.util.ArrayList;
import java.util.List;

/** The mod on Fabric: what the Forge mod's constructor, its registry events and FMLCommonSetupEvent did. */
public final class IceAndFireFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModConfigEvents.loading(IceAndFire.MODID).register(CommonProxy::onModConfigEvent);
        ForgeConfigRegistry.INSTANCE.register(IceAndFire.MODID, ModConfig.Type.CLIENT, ConfigHolder.CLIENT_SPEC);
        ForgeConfigRegistry.INSTANCE.register(IceAndFire.MODID, ModConfig.Type.COMMON, ConfigHolder.SERVER_SPEC);
        if (!paulevs.edenring.ModParts.ICE_AND_FIRE) {
            return; // content = "eden_ring"
        }
        paulevs.edenring.PartData.add("ice_and_fire", "Ice and Fire");

        IafSoundRegistry.registerSoundEvents();
        IafEntityRegistry.ENTITIES.register();
        IafBlockRegistry.BLOCKS.register();
        IafItemRegistry.registerItems();
        IafItemRegistry.ITEMS.register();
        IafItemRegistry.setRepairMaterials();
        IafTileEntityRegistry.TYPES.register();
        IafTabRegistry.TAB_REGISTER.register();
        IafPlacementFilterRegistry.PLACEMENT_MODIFIER_TYPES.register();
        IafWorldRegistry.FEATURES.register();
        IafRecipeRegistry.RECIPE_TYPE.register();
        IafBannerPatterns.BANNERS.register();
        IafStructureTypes.STRUCTURE_TYPES.register();
        IafContainerRegistry.CONTAINERS.register();
        IafRecipeSerializers.SERIALIZERS.register();
        IafProcessors.PROCESSORS.register();
        IafVillagerRegistry.POI_TYPES.register();
        // Forge does this for every registered job site; without it villagers never find the lectern
        PoiTypes.registerBlockStates(BuiltInRegistries.POINT_OF_INTEREST_TYPE.wrapAsHolder(IafVillagerRegistry.SCRIBE_POI.get()), IafVillagerRegistry.SCRIBE_POI.get().matchingStates());
        IafVillagerRegistry.PROFESSIONS.register();
        IafEntityRegistry.bakeAttributes(new EntityAttributeCreationEvent());

        IceAndFire.PROXY.init();
        MinecraftForge.EVENT_BUS.register(CapabilityHandler.class);
        MinecraftForge.EVENT_BUS.register(ServerEvents.class);
        registerServerLifecycle();
        registerGameEvents();
        registerBiomeModifications();
        registerStorages();
        registerTrades();

        IceAndFire.registerMessages();
        IceAndFire.PROXY.setup();
        IafLootRegistry.init();
        IafRecipeRegistry.preInit();
        IafEntityRegistry.commonSetup();
        IceAndFire.PROXY.postInit();
    }

    private static void registerServerLifecycle() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(RiderChunks::tick);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ServerLifecycleHooks.setCurrentServer(server);
            MinecraftForge.EVENT_BUS.post(new ServerAboutToStartEvent(server));
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> IceAndFire.onServerStarted());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ServerLifecycleHooks.setCurrentServer(null);
            com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.DELAYED_SUMMONS.clear();
        });
    }

    /** The events that Fabric API has at the same place as Forge; the others are mixins */
    private static void registerGameEvents() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(entity));
            if (entity instanceof IForgeEntity own) {
                own.onAddedToWorld();
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof IForgeEntity own) {
                own.onRemovedFromWorld();
            }
        });
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
            !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            var event = new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos());
            return MinecraftForge.EVENT_BUS.post(event) ? event.getCancellationResult() : InteractionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player.isSpectator() || player.getCooldowns().isOnCooldown(player.getItemInHand(hand).getItem())) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }
            var event = new PlayerInteractEvent.RightClickItem(player, hand);
            return new InteractionResultHolder<>(MinecraftForge.EVENT_BUS.post(event) ? event.getCancellationResult() : InteractionResult.PASS, player.getItemInHand(hand));
        });
    }

    /** The two biome modifiers of the Forge mod, iceandfire:iaf_features and iceandfire:iaf_mob_spawns */
    private static void registerBiomeModifications() {
        BiomeModifications.create(new ResourceLocation(IceAndFire.MODID, "iaf_features")).add(ModificationPhase.ADDITIONS, BiomeSelectors.all(),
            (selection, context) -> IafWorldRegistry.addFeatures(selection.getBiomeRegistryEntry(), new ModifiableBiomeInfo.BiomeInfo.Builder(context)));
        BiomeModifications.create(new ResourceLocation(IceAndFire.MODID, "iaf_mob_spawns")).add(ModificationPhase.ADDITIONS, BiomeSelectors.all(),
            (selection, context) -> IafEntityRegistry.addSpawners(selection.getBiomeRegistryEntry(), new ModifiableBiomeInfo.BiomeInfo.Builder(context)));
    }

    /**
     * Hoppers and pipes, the item handlers of the Forge mod. The podium, the lectern and the forge core are containers,
     * which hoppers use as they are.
     */
    private static void registerStorages() {
        ItemStorage.SIDED.registerForBlockEntity((brick, side) -> {
            TileEntityDragonforge core = brick.getConnectedTileEntity();
            return core != null ? InventoryStorage.of(core, side) : null;
        }, IafTileEntityRegistry.DRAGONFORGE_BRICK.get());
        ItemStorage.SIDED.registerForBlockEntity((input, side) -> {
            TileEntityDragonforge core = input.getCore();
            return core != null ? InventoryStorage.of(core, side) : null;
        }, IafTileEntityRegistry.DRAGONFORGE_INPUT.get());
        ItemStorage.SIDED.registerForBlockEntity((jar, side) -> side == Direction.DOWN ? new PixieJarStorage(jar) : null,
            IafTileEntityRegistry.PIXIE_JAR.get());
    }

    private static void registerTrades() {
        for (int level = 1; level <= 5; level++) {
            int tradeLevel = level;
            TradeOfferHelper.registerVillagerOffers(IafVillagerRegistry.SCRIBE.get(), level, factories -> {
                Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = new Int2ObjectOpenHashMap<>();
                for (int other = 1; other <= 5; other++) {
                    trades.put(other, other == tradeLevel ? factories : new ArrayList<>());
                }
                IafVillagerRegistry.addScribeTrades(trades);
            });
        }
    }
}
