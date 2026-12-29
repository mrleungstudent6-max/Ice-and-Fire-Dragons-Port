package paulevs.edenring.platform;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.client.LevelSubmits;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the client side of the Eden Ring asks of the mod loader: Fabric */
public final class EdenClientPlatform {
	private EdenClientPlatform() {}

	public static void renderLayer(Block block, ChunkSectionLayer layer) {
		BlockRenderLayerMap.putBlock(block, layer);
	}

	public static void blockColor(BlockColor color, Block... blocks) {
		ColorProviderRegistry.BLOCK.register(color, blocks);
	}

	public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		BlockEntityRendererRegistry.register(type, renderer);
	}

	public static <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererProvider<T> renderer) {
		EntityRendererRegistry.register(type, renderer);
	}

	public static void modelLayer(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
		EntityModelLayerRegistry.registerModelLayer(location, layer::get);
	}

	public static void particle(SimpleParticleType type, Function<SpriteSet, ParticleProvider<SimpleParticleType>> factory) {
		ParticleFactoryRegistry.getInstance().register(type, factory::apply);
	}

	/** Something drawn in the level, after its entities */
	public static void levelSubmits(Consumer<LevelSubmits> renderer) {
		WorldRenderEvents.BEFORE_ENTITIES.register(context -> renderer.accept(new LevelSubmits(context.worldState(), context.commandQueue(), context.matrices())));
	}

	/** What the camera sees, before anything of the frame is drawn */
	public static void frustum(Consumer<Frustum> user) {
		WorldRenderEvents.END_EXTRACTION.register(context -> user.accept(context.frustum()));
	}
}
