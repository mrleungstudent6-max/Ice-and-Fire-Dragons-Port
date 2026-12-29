package paulevs.edenring.platform;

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
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import paulevs.edenring.client.LevelSubmits;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the client side of the Eden Ring asks of the mod loader: NeoForge. Its events come later: kept until then */
public final class EdenClientPlatform {
	public static final Map<Block, ChunkSectionLayer> LAYERS = new IdentityHashMap<>();
	public static final List<Consumer<RegisterColorHandlersEvent.Block>> BLOCK_COLORS = new ArrayList<>();
	public static final List<Consumer<EntityRenderersEvent.RegisterRenderers>> RENDERERS = new ArrayList<>();
	public static final List<Consumer<RegisterParticleProvidersEvent>> PARTICLES = new ArrayList<>();
	public static final Map<ModelLayerLocation, Supplier<LayerDefinition>> MODEL_LAYERS = new IdentityHashMap<>();
	public static final List<Consumer<LevelSubmits>> LEVEL_SUBMITS = new ArrayList<>();
	public static final List<Consumer<Frustum>> FRUSTUM = new ArrayList<>();

	private EdenClientPlatform() {}

	public static void renderLayer(Block block, ChunkSectionLayer layer) {
		LAYERS.put(block, layer);
	}

	public static void blockColor(BlockColor color, Block... blocks) {
		BLOCK_COLORS.add(event -> event.register(color, blocks));
	}

	public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		RENDERERS.add(event -> event.registerBlockEntityRenderer(type, renderer));
	}

	public static <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererProvider<T> renderer) {
		RENDERERS.add(event -> event.registerEntityRenderer(type, renderer));
	}

	public static void modelLayer(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
		MODEL_LAYERS.put(location, layer);
	}

	public static void particle(SimpleParticleType type, Function<SpriteSet, ParticleProvider<SimpleParticleType>> factory) {
		PARTICLES.add(event -> event.registerSpriteSet(type, factory::apply));
	}

	/** Something drawn in the level, after its entities */
	public static void levelSubmits(Consumer<LevelSubmits> renderer) {
		LEVEL_SUBMITS.add(renderer);
	}

	/** What the camera sees, before anything of the frame is drawn */
	public static void frustum(Consumer<Frustum> user) {
		FRUSTUM.add(user);
	}
}
