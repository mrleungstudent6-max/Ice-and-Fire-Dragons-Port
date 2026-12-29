package paulevs.edenring.platform;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** What the Eden Ring asks of the mod loader: NeoForge (eden/src/fabric has the same class for Fabric). Its events come later: kept until then */
public final class EdenPlatform {
	public static final Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> ATTRIBUTES = new IdentityHashMap<>();
	public static final List<Consumer<RegisterSpawnPlacementsEvent>> SPAWN_PLACEMENTS = new ArrayList<>();
	public static final Map<BlockEntityType<?>, List<Block>> BLOCK_ENTITIES = new IdentityHashMap<>();
	public static final Map<Item, Integer> FUELS = new IdentityHashMap<>();
	public static final List<TagKey<Item>> NOT_FUEL = new ArrayList<>();
	public static final Set<Block> SOILS = new HashSet<>();

	public static final List<WoodType> WOODS = new ArrayList<>();

	private EdenPlatform() {}

	public static SimpleParticleType particle() {
		return new SimpleParticleType(false);
	}

	public static CreativeModeTab.Builder creativeTab() {
		return CreativeModeTab.builder();
	}

	/** A copy of oak: its sounds are the default */
	public static WoodType woodType(Identifier id, BlockSetType set) {
		WoodType type = WoodType.register(new WoodType(id.toString(), set));
		WOODS.add(type);
		return type;
	}

	public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
		return new BlockEntityType<>(factory, Set.of(blocks));
	}

	/** Lets a block of the mod use a block entity of the game */
	public static void supports(BlockEntityType<?> type, Block block) {
		BLOCK_ENTITIES.computeIfAbsent(type, t -> new ArrayList<>()).add(block);
	}

	/** @param ignite the chance to catch fire, @param burn the chance to burn away */
	public static void flammable(Block block, int ignite, int burn) {
		((FireBlock) Blocks.FIRE).setFlammable(block, ignite, burn);
	}

	public static void fuel(ItemLike item, int ticks) {
		FUELS.put(item.asItem(), ticks);
	}

	public static void notFuel(TagKey<Item> items) {
		NOT_FUEL.add(items);
	}

	/** NeoForge reads these from data: neoforge/src/main/resources/resourcepacks/eden_ring/data/neoforge/data_maps/item/compostables.json */
	public static void compostable(ItemLike item, float chance) {}

	/** A shovel makes a path of it, a hoe farmland */
	public static void soil(Block block) {
		SOILS.add(block);
	}

	public static void attributes(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder attributes) {
		ATTRIBUTES.put(type, attributes);
	}

	public static <T extends Mob> void spawnPlacement(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
		SPAWN_PLACEMENTS.add(event -> event.register(type, placement, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE));
	}
}
