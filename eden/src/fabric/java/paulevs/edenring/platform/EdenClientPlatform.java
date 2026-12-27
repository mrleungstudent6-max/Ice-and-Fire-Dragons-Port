package paulevs.edenring.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.client.LevelView;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the client side of the Eden Ring asks of the mod loader: Fabric */
public final class EdenClientPlatform {
	public interface ItemDraw {
		void render(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay);
	}

	private EdenClientPlatform() {}

	private static LevelView view(WorldRenderContext context) {
		return new LevelView(context.world(), context.camera(), context.matrixStack(), context.positionMatrix(), context.projectionMatrix(),
			context.tickCounter().getGameTimeDeltaPartialTick(false), context.frustum(), context.consumers());
	}

	public static void renderLayer(Block block, RenderType layer) {
		BlockRenderLayerMap.INSTANCE.putBlock(block, layer);
	}

	public static void blockColor(BlockColor color, Block... blocks) {
		ColorProviderRegistry.BLOCK.register(color, blocks);
	}

	public static void itemColor(ItemColor color, Block... blocks) {
		ColorProviderRegistry.ITEM.register(color, blocks);
	}

	public static void itemRenderer(Block block, ItemDraw draw) {
		BuiltinItemRendererRegistry.INSTANCE.register(block, (stack, mode, poseStack, buffers, light, overlay) -> draw.render(poseStack, buffers, light, overlay));
	}

	public static <T extends BlockEntity> void blockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T> renderer) {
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

	public static void beforeEntities(Consumer<LevelView> renderer) {
		WorldRenderEvents.BEFORE_ENTITIES.register(context -> renderer.accept(view(context)));
	}

	public static void afterTranslucent(Consumer<LevelView> renderer) {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> renderer.accept(view(context)));
	}

	/** The sky of a dimension, which has no clouds of the game then */
	public static void sky(ResourceKey<Level> dimension, Consumer<LevelView> renderer) {
		DimensionRenderingRegistry.registerSkyRenderer(dimension, context -> renderer.accept(view(context)));
		DimensionRenderingRegistry.registerCloudRenderer(dimension, context -> {});
	}
}
