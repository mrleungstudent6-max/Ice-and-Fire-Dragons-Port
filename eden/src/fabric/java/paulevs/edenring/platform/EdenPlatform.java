package paulevs.edenring.platform;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;

/** What the Eden Ring asks of the mod loader: Fabric (eden/src/neoforge has the same class for NeoForge) */
public final class EdenPlatform {
	private EdenPlatform() {}

	public static SimpleParticleType particle() {
		return FabricParticleTypes.simple();
	}

	public static CreativeModeTab.Builder creativeTab() {
		return FabricCreativeModeTab.builder();
	}

	public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
		return FabricBlockEntityTypeBuilder.<T>create(factory::create, blocks).build();
	}

	/** Lets a block of the mod use a block entity of the game */
	public static void supports(BlockEntityType<?> type, Block block) {
		type.addValidBlock(block);
	}

	/** @param ignite the chance to catch fire, @param burn the chance to burn away */
	public static void flammable(Block block, int ignite, int burn) {
		FlammableBlockRegistry.getDefaultInstance().add(block, ignite, burn);
	}

	public static void attributes(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder attributes) {
		FabricDefaultAttributeRegistry.register(type, attributes);
	}

	public static <T extends Mob> void spawnPlacement(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
		SpawnPlacements.register(type, placement, heightmap, predicate);
	}
}
