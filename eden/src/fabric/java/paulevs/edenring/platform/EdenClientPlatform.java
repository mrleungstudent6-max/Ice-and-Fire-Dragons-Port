package paulevs.edenring.platform;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.client.LevelSubmits;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the client side of the Eden Ring asks of the mod loader: Fabric */
public final class EdenClientPlatform {
	private EdenClientPlatform() {}

	public static void blockTint(List<BlockTintSource> tints, Block... blocks) {
		BlockColorRegistry.register(tints, blocks);
	}

	public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), renderer);
	}

	public static <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererProvider<T> renderer) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer);
	}

	public static void modelLayer(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
		ModelLayerRegistry.registerModelLayer(location, layer::get);
	}

	public static void particle(SimpleParticleType type, Function<SpriteSet, ParticleProvider<SimpleParticleType>> factory) {
		ParticleProviderRegistry.getInstance().register(type, factory::apply);
	}

	/** Something drawn in the level, after its entities */
	public static void levelSubmits(Consumer<LevelSubmits> renderer) {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> renderer.accept(new LevelSubmits(context.levelState(), context.submitNodeCollector(), context.poseStack())));
	}
}
