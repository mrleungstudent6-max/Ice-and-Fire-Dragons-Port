package paulevs.edenring.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;
import net.minecraftforge.resource.PathPackResources;
import paulevs.edenring.EdenRing;
import paulevs.edenring.ModParts;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.wood.WoodSet;

import java.util.List;

/** The second mod of this jar on Forge, and the packs of both (one mod for the game: what is played is an option, {@link ModParts}) */
public final class EdenRingForge {
	private EdenRingForge() {}

	public static void init(IEventBus modBus) {
		modBus.addListener(EdenRingForge::addPacks);
		if (!ModParts.EDEN_RING) return;
		modBus.addListener(EdenRingForge::register);
		modBus.addListener((EntityAttributeCreationEvent event) -> event.put(EdenEntities.DISKWING, DiskwingEntity.createMobAttributes().build()));
		MinecraftForge.EVENT_BUS.addListener(EdenRingForge::useTool);
		MinecraftForge.EVENT_BUS.addListener((FurnaceFuelBurnTimeEvent event) -> {
			if (event.getItemStack().is(EdenBlocks.AURITIS_SAPLING.asItem())) event.setBurnTime(100);
			else if (event.getItemStack().is(EdenBlocks.NO_FUEL)) event.setBurnTime(0);
		});
		MinecraftForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
			var books = EdenRing.guideBooks(event.getName());
			if (books != null) event.getTable().addPool(books.name("edenring_guide_book").build());
		});
		if (FMLEnvironment.dist == Dist.CLIENT) EdenRingForgeClient.init(modBus);
	}

	/** Forge opens one registry after the other; blocks, items, block entities… of the Eden Ring are made together, in the order of the mod */
	private static void register(RegisterEvent event) {
		if (event.getRegistryKey() != Registry.BLOCK_REGISTRY) return;
		List<ForgeRegistry<?>> others = List.of(registry(Registry.ITEM_REGISTRY), registry(Registry.BLOCK_ENTITY_TYPE_REGISTRY), registry(Registry.ENTITY_TYPE_REGISTRY),
			registry(Registry.PARTICLE_TYPE_REGISTRY), registry(Registry.SOUND_EVENT_REGISTRY), registry(Registry.PAINTING_VARIANT_REGISTRY),
			registry(Registry.FEATURE_REGISTRY), registry(Registry.RECIPE_SERIALIZER_REGISTRY));
		others.forEach(ForgeRegistry::unfreeze);
		EdenRing.init();
		others.forEach(ForgeRegistry::freeze);
	}

	private static ForgeRegistry<?> registry(ResourceKey<? extends Registry<?>> key) {
		return RegistryManager.ACTIVE.getRegistry(key.location());
	}

	/** Recipes, tags, world generation… of the two mods are packs inside the jar (resourcepacks/), switched on with their mod */
	private static void addPacks(AddPackFindersEvent event) {
		if (ModParts.ICE_AND_FIRE && event.getPackType() == PackType.SERVER_DATA) add(event, "ice_and_fire", "Ice and Fire");
		if (ModParts.EDEN_RING) add(event, "eden_ring", "Eden Ring");
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
		if (ModParts.ICE_AND_FIRE) add64x(event, "ice_and_fire_64x", "Ice and Fire 64x");
		if (ModParts.EDEN_RING) add64x(event, "eden_ring_64x", "Eden Ring 64x");
	}

	private static void add(AddPackFindersEvent event, String name, String title) {
		var path = ModList.get().getModFileById("iceandfire").getFile().findResource("resourcepacks/" + name);
		// textures from the bottom: under the resource packs of the player, also with the options of a game that did not have this pack yet
		Pack.Position position = event.getPackType() == PackType.CLIENT_RESOURCES ? Pack.Position.BOTTOM : Pack.Position.TOP;
		event.addRepositorySource((packs, factory) -> packs.accept(Pack.create("iceandfire/" + name, true, () -> new PathPackResources(title, path),
			(id, component, required, resources, metadata, defaultPosition, source, hidden) -> factory.create(id, Component.literal(title), required, resources, metadata, defaultPosition, source, hidden),
			position, PackSource.BUILT_IN)));
	}

	/** 64x textures: off until the player switches them on in the resource pack screen */
	private static void add64x(AddPackFindersEvent event, String name, String title) {
		var path = ModList.get().getModFileById("iceandfire").getFile().findResource("resourcepacks/" + name);
		event.addRepositorySource((packs, factory) -> packs.accept(Pack.create("iceandfire/" + name, false, () -> new PathPackResources(title, path),
			(id, component, required, resources, metadata, defaultPosition, source, hidden) -> factory.create(id, Component.literal(title), required, resources, metadata, defaultPosition, source, hidden),
			Pack.Position.TOP, PackSource.BUILT_IN)));
	}

	/** Axe on logs, shovel and hoe on the grass of the Eden Ring */
	private static void useTool(BlockEvent.BlockToolModificationEvent event) {
		ToolAction action = event.getToolAction();
		Block block = event.getState().getBlock();
		if (action == ToolActions.AXE_STRIP) {
			Block stripped = WoodSet.stripped(block);
			if (stripped != null) event.setFinalState(stripped.withPropertiesOf(event.getState()));
		}
		else if (block != EdenBlocks.EDEN_GRASS_BLOCK && block != EdenBlocks.EDEN_MYCELIUM) return;
		else if (action == ToolActions.SHOVEL_FLATTEN) event.setFinalState(Blocks.DIRT_PATH.defaultBlockState());
		else if (action == ToolActions.HOE_TILL) {
			BlockPos above = event.getPos().above();
			if (event.getContext().getClickedFace() != Direction.DOWN && event.getLevel().getBlockState(above).isAir()) event.setFinalState(Blocks.FARMLAND.defaultBlockState());
		}
	}
}
