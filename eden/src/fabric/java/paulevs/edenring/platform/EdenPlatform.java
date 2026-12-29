package paulevs.edenring.platform;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FlattenableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistryEvents;
import net.fabricmc.fabric.api.registry.TillableBlockRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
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
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.Heightmap;

/** What the Eden Ring asks of the mod loader: Fabric (eden/src/neoforge has the same class for NeoForge) */
public final class EdenPlatform {
	private EdenPlatform() {}

	public static SimpleParticleType particle() {
		return FabricParticleTypes.simple();
	}

	public static CreativeModeTab.Builder creativeTab() {
		return FabricItemGroup.builder();
	}

	/** A copy of oak: its sounds */
	public static WoodType woodType(Identifier id, BlockSetType set) {
		return WoodTypeBuilder.copyOf(WoodType.OAK).register(id, set);
	}

	public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
		return FabricBlockEntityTypeBuilder.<T>create(factory::create, blocks).build();
	}

	/** Lets a block of the mod use a block entity of the game */
	public static void supports(BlockEntityType<?> type, Block block) {
		type.addSupportedBlock(block);
	}

	/** @param ignite the chance to catch fire, @param burn the chance to burn away */
	public static void flammable(Block block, int ignite, int burn) {
		FlammableBlockRegistry.getDefaultInstance().add(block, ignite, burn);
	}

	public static void fuel(ItemLike item, int ticks) {
		FuelRegistryEvents.BUILD.register((builder, context) -> builder.add(item, ticks));
	}

	public static void notFuel(TagKey<Item> items) {
		FuelRegistryEvents.EXCLUSIONS.register((builder, context) -> builder.remove(items));
	}

	public static void compostable(ItemLike item, float chance) {
		CompostingChanceRegistry.INSTANCE.add(item, chance);
	}

	/** A shovel makes a path of it, a hoe farmland */
	public static void soil(Block block) {
		FlattenableBlockRegistry.register(block, Blocks.DIRT_PATH.defaultBlockState());
		TillableBlockRegistry.register(block, HoeItem::onlyIfAirAbove, Blocks.FARMLAND.defaultBlockState());
	}

	public static void attributes(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder attributes) {
		FabricDefaultAttributeRegistry.register(type, attributes);
	}

	public static <T extends Mob> void spawnPlacement(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
		SpawnPlacements.register(type, placement, heightmap, predicate);
	}
}
