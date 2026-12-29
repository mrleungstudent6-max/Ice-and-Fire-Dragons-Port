package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import com.github.alexthe666.iceandfire.client.render.SubmitNodeCollector;
import paulevs.edenring.client.LevelView;
import paulevs.edenring.platform.EdenClientPlatform;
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
			.withUniform("Projection", UniformType.UNIFORM_BUFFER)
			.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
				.withSampler("Sampler0")
				.withVertexShader("core/position_tex_color")
				.withFragmentShader("core/position_tex_color")
				.withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
				.withCull(false)
				.withDepthWrite(false)
				.withBlend(BlendFunction.TRANSLUCENT)
				.build();
			plain = RenderType.create("edenring_" + name, 1536, false, true, pipeline, RenderType.CompositeState.builder()
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false)).createCompositeState(false));
			ordered = RenderType.entityTranslucentEmissive(texture);
		}

		private RenderType get(boolean improvedTransparency) {
			return improvedTransparency ? ordered : plain;
		}
	}

	public static void init() {
		EdenClientPlatform.afterTranslucent(EdenSprites::submit);
	}

	private static void submit(LevelView view) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || !level.dimension().equals(EdenRing.EDEN_RING_KEY)) return;
		PoseStack poseStack = view.poseStack();
		Camera camera = view.camera();
		EdenFog.frustum = view.frustum();
		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		SubmitNodeCollector collector = new SubmitNodeCollector(buffers);
		boolean improved = Minecraft.useShaderTransparency();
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
