package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import com.github.alexthe666.iceandfire.client.render.SubmitNodeCollector;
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

	private static final class Layer {
		private final RenderType plain;
		private final RenderType ordered;

		private Layer(String name) {
			ResourceLocation texture = EdenRing.makeID("textures/environment/" + name + ".png");
			RenderPipeline pipeline = RenderPipeline.builder()
				.withLocation(EdenRing.makeID("pipeline/" + name))
			.withUniform("ProjMat", UniformType.MATRIX4X4)
			.withUniform("ModelViewMat", UniformType.MATRIX4X4)
			.withUniform("ColorModulator", UniformType.VEC4)
				.withSampler("Sampler0")
				.withVertexShader("core/position_tex_color")
				.withFragmentShader("core/position_tex_color")
				.withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
				.withCull(false)
				.withDepthWrite(false)
				.withBlend(BlendFunction.TRANSLUCENT)
				.build();
			plain = RenderType.create("edenring_" + name, 1536, false, true, pipeline, RenderType.CompositeState.builder()
				.setTextureState(new RenderStateShard.TextureStateShard(texture, net.minecraft.util.TriState.FALSE, false)).createCompositeState(false));
			ordered = RenderType.entityTranslucentEmissive(texture);
		}

		private RenderType get(boolean improvedTransparency) {
			return improvedTransparency ? ordered : plain;
		}
	}

	public static void init() {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(EdenSprites::submit);
		// not the clouds of the game, these are the islands' own (since 1.21.6 the dimension type says so)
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
		float partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		int distance = minecraft.options.getEffectiveRenderDistance() << 1 | 1;
		if (minecraft.options.cloudStatus().get() != CloudStatus.OFF) {
			CLOUD_GRID.update(level, camera, distance, partialTicks, true);
			if (!CLOUD_GRID.isEmpty()) collector.submitCustomGeometry(poseStack, CLOUDS.get(improved), CLOUD_GRID.geometry());
			buffers.endBatch();
		}
		LIGHTNING_GRID.update(level, camera, distance, partialTicks, false);
		if (!LIGHTNING_GRID.isEmpty()) collector.submitCustomGeometry(poseStack, LIGHTNING.get(improved), LIGHTNING_GRID.geometry());
		buffers.endBatch();
	}
}
