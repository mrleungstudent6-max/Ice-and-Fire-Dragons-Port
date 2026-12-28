package paulevs.edenring.platform;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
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
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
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
	public static final List<Consumer<RegisterColorHandlersEvent.BlockTintSources>> BLOCK_TINTS = new ArrayList<>();
	public static final List<Runnable> BLOCK_ENTITY_RENDERERS = new ArrayList<>();
	public static final List<Runnable> ENTITY_RENDERERS = new ArrayList<>();
	public static final List<Runnable> PARTICLES = new ArrayList<>();
	public static final Map<ModelLayerLocation, Supplier<LayerDefinition>> MODEL_LAYERS = new IdentityHashMap<>();
	public static final List<Consumer<LevelSubmits>> LEVEL_SUBMITS = new ArrayList<>();

	private EdenClientPlatform() {}

	public static void blockTint(List<BlockTintSource> tints, Block... blocks) {
		BLOCK_TINTS.add(event -> event.register(tints, blocks));
	}

	public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		BLOCK_ENTITY_RENDERERS.add(() -> Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), renderer));
	}

	public static <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererProvider<T> renderer) {
		ENTITY_RENDERERS.add(() -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer));
	}

	public static void modelLayer(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
		MODEL_LAYERS.put(location, layer);
	}

	public static void particle(SimpleParticleType type, Function<SpriteSet, ParticleProvider<SimpleParticleType>> factory) {
		PARTICLES.add(() -> Registry.register(BuiltInClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type), ParticleResources.instantiateSpriteParticleRegistration(type, factory::apply)));
	}

	/** Something drawn in the level, after its entities */
	public static void levelSubmits(Consumer<LevelSubmits> renderer) {
		LEVEL_SUBMITS.add(renderer);
	}
}
