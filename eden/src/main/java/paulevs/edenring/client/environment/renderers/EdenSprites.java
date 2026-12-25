package paulevs.edenring.client.environment.renderers;

import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import paulevs.edenring.client.SubmitNodeCollector;
import net.minecraft.resources.ResourceLocation;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.environment.EdenFog;
import paulevs.edenring.client.environment.animation.SpriteGrid;
import paulevs.edenring.client.environment.weather.CloudAnimation;
import paulevs.edenring.client.environment.weather.LightningAnimation;
import paulevs.edenring.registries.EdenBiomes;

/** The clouds between the islands and the lightnings of the brainstorm biome */
public final class EdenSprites {
	private static final Layer CLOUDS = new Layer("clouds");
	private static final Layer LIGHTNING = new Layer("lightning");
	private static final SpriteGrid CLOUD_GRID = new SpriteGrid(CloudAnimation::new, (biome, random) -> biome == null ? 0 : random.nextInt(16) == 0 ? 1 : 0);
	private static final SpriteGrid LIGHTNING_GRID = new SpriteGrid(LightningAnimation::new, (biome, random) -> EdenBiomes.BRAINSTORM.equals(biome) ? random.nextInt(3) : 0);

	private EdenSprites() {}

	/** Only for the parts of a render type, which are protected */
	private static final class Types extends RenderType {
		private Types() {
			super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
		}

		private static RenderType plain(String name, ResourceLocation texture) {
			return create(name, DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder()
				.setShaderState(new ShaderStateShard(GameRenderer::getPositionColorTexShader))
				.setTextureState(new TextureStateShard(texture, false, false))
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setCullState(NO_CULL)
				.setWriteMaskState(COLOR_WRITE)
				.createCompositeState(false));
		}

		/** For the fabulous graphics: into the target of the translucent blocks, and with depth */
		private static RenderType ordered(String name, ResourceLocation texture) {
			return create(name, DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder()
				.setShaderState(new ShaderStateShard(GameRenderer::getPositionColorTexShader))
				.setTextureState(new TextureStateShard(texture, false, false))
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setCullState(NO_CULL)
				.setOutputState(TRANSLUCENT_TARGET)
				.createCompositeState(false));
		}
	}

	private static final class Layer {
		private final RenderType plain;
		private final RenderType ordered;

		private Layer(String name) {
			ResourceLocation texture = EdenRing.makeID("textures/environment/" + name + ".png");
			plain = Types.plain("edenring_" + name, texture);
			ordered = Types.ordered("edenring_" + name + "_ordered", texture);
		}

		private RenderType get(boolean improvedTransparency) {
			return improvedTransparency ? ordered : plain;
		}
	}

	public static void init() {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(EdenSprites::submit);
		DimensionRenderingRegistry.registerSkyRenderer(EdenRing.EDEN_RING_KEY, EdenSkyRenderer::render);
		// the islands are above the clouds of the game
		DimensionRenderingRegistry.registerCloudRenderer(EdenRing.EDEN_RING_KEY, context -> {});
	}

	private static void submit(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || !level.dimension().equals(EdenRing.EDEN_RING_KEY)) return;
		PoseStack poseStack = context.matrixStack();
		Camera camera = context.camera();
		EdenFog.frustum = context.frustum();
		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		SubmitNodeCollector collector = new SubmitNodeCollector(buffers);
		boolean improved = context.advancedTranslucency();
		float partialTicks = context.tickDelta();
		int distance = minecraft.options.getEffectiveRenderDistance() << 1 | 1;
		if (minecraft.options.renderClouds != CloudStatus.OFF) {
			CLOUD_GRID.update(level, camera, distance, partialTicks, true);
			if (!CLOUD_GRID.isEmpty()) collector.submitCustomGeometry(poseStack, CLOUDS.get(improved), CLOUD_GRID.geometry());
			buffers.endBatch();
		}
		LIGHTNING_GRID.update(level, camera, distance, partialTicks, false);
		if (!LIGHTNING_GRID.isEmpty()) collector.submitCustomGeometry(poseStack, LIGHTNING.get(improved), LIGHTNING_GRID.geometry());
		buffers.endBatch();
	}
}
