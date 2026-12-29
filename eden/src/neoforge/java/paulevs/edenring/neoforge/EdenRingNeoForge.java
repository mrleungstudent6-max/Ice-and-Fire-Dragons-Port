package paulevs.edenring.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import paulevs.edenring.EdenRing;
import paulevs.edenring.ModParts;
import paulevs.edenring.platform.EdenPlatform;
import paulevs.edenring.wood.WoodSet;

/** The second mod of this jar on NeoForge, and the packs of both (one mod for the game: what is played is an option, {@link ModParts}) */
@Mod("iceandfire")
public final class EdenRingNeoForge {
	public EdenRingNeoForge(IEventBus modBus) {
		modBus.addListener(EdenRingNeoForge::addPacks);
		if (!ModParts.EDEN_RING) return;
		// every registry is open during these events: all at once, in the order of the mod
		modBus.addListener((RegisterEvent event) -> {
			if (event.getRegistryKey() == Registries.BLOCK) EdenRing.init();
		});
		modBus.addListener((EntityAttributeCreationEvent event) -> EdenPlatform.ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.build())));
		modBus.addListener((RegisterSpawnPlacementsEvent event) -> EdenPlatform.SPAWN_PLACEMENTS.forEach(placement -> placement.accept(event)));
		modBus.addListener((BlockEntityTypeAddBlocksEvent event) -> EdenPlatform.BLOCK_ENTITIES.forEach((type, blocks) -> event.modify(type, blocks.toArray(Block[]::new))));

		// an axe on the logs of the Eden Ring
		NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
			InteractionResult result = WoodSet.strip(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
			if (result == InteractionResult.PASS) return;
			event.setCanceled(true);
			event.setCancellationResult(result);
		});
		NeoForge.EVENT_BUS.addListener(EdenRingNeoForge::useTool);
		NeoForge.EVENT_BUS.addListener((FurnaceFuelBurnTimeEvent event) -> {
			Integer ticks = EdenPlatform.FUELS.get(event.getItemStack().getItem());
			if (ticks != null) event.setBurnTime(ticks);
			else if (EdenPlatform.NOT_FUEL.stream().anyMatch(event.getItemStack()::is)) event.setBurnTime(0);
		});
		NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
			LootPool.Builder books = EdenRing.guideBooks(event.getName());
			if (books != null) event.getTable().addPool(books.name("edenring_guide_book").build());
		});
	}

	/** Shovel and hoe on the grass of the Eden Ring */
	private static void useTool(BlockEvent.BlockToolModificationEvent event) {
		if (!EdenPlatform.SOILS.contains(event.getState().getBlock())) return;
		if (event.getItemAbility() == ItemAbilities.SHOVEL_FLATTEN) event.setFinalState(Blocks.DIRT_PATH.defaultBlockState());
		else if (event.getItemAbility() == ItemAbilities.HOE_TILL) {
			BlockPos above = event.getPos().above();
			if (event.getContext().getClickedFace() != Direction.DOWN && event.getLevel().getBlockState(above).isAir()) event.setFinalState(Blocks.FARMLAND.defaultBlockState());
		}
	}

	/** Recipes, tags, world generation, item models… of the two mods are packs inside the jar (resourcepacks/), switched on with their mod */
	private static void addPacks(AddPackFindersEvent event) {
		if (ModParts.ICE_AND_FIRE) add(event, "ice_and_fire", "Ice and Fire");
		if (ModParts.EDEN_RING) add(event, "eden_ring", "Eden Ring");
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
		if (ModParts.ICE_AND_FIRE) add64x(event, "ice_and_fire_64x", "Ice and Fire 64x");
		if (ModParts.EDEN_RING) add64x(event, "eden_ring_64x", "Eden Ring 64x");
	}

	private static void add(AddPackFindersEvent event, String pack, String title) {
		// textures from the bottom: under the resource packs of the player, also with the options of a game that did not have this pack yet
		Pack.Position position = event.getPackType() == PackType.CLIENT_RESOURCES ? Pack.Position.BOTTOM : Pack.Position.TOP;
		event.addPackFinders(Identifier.fromNamespaceAndPath("iceandfire", "resourcepacks/" + pack), event.getPackType(), Component.literal(title), PackSource.BUILT_IN, true, position);
	}

	/** 64x textures: off until the player switches them on in the resource pack screen */
	private static void add64x(AddPackFindersEvent event, String pack, String title) {
		event.addPackFinders(Identifier.fromNamespaceAndPath("iceandfire", "resourcepacks/" + pack), event.getPackType(), Component.literal(title), PackSource.BUILT_IN, false, Pack.Position.TOP);
	}
}
