package paulevs.edenring.platform;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.client.LevelView;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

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
	public static final Map<ModelLayerLocation, Supplier<LayerDefinition>> MODEL_LAYERS = new IdentityHashMap<>();
	public static final List<Consumer<RegisterParticleProvidersEvent>> PARTICLES = new ArrayList<>();
	public static final List<Consumer<LevelView>> BEFORE_ENTITIES = new ArrayList<>();
	public static final List<Consumer<LevelView>> AFTER_TRANSLUCENT = new ArrayList<>();

	private EdenClientPlatform() {}

	public static void renderLayer(Block block, ChunkSectionLayer layer) {
		LAYERS.put(block, layer);
	}

	public static void blockColor(BlockColor color, Block... blocks) {
		BLOCK_COLORS.add(event -> event.register(color, blocks));
	}

	public static <T extends BlockEntity> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T> renderer) {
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

	public static void beforeEntities(Consumer<LevelView> renderer) {
		BEFORE_ENTITIES.add(renderer);
	}

	public static void afterTranslucent(Consumer<LevelView> renderer) {
		AFTER_TRANSLUCENT.add(renderer);
	}
}
