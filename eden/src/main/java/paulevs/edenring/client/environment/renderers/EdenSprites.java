package paulevs.edenring.client.environment.renderers;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import paulevs.edenring.EdenRing;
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
			Identifier texture = EdenRing.makeID("textures/environment/" + name + ".png");
			RenderPipeline pipeline = RenderPipeline.builder()
				.withLocation(EdenRing.makeID("pipeline/" + name))
				.withBindGroupLayout(BindGroupLayouts.PROJECTION)
				.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
				.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
				.withVertexShader("core/position_tex_color")
				.withFragmentShader("core/position_tex_color")
				.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
				.withPrimitiveTopology(PrimitiveTopology.QUADS)
				.withCull(false)
				.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
				.build();
			plain = RenderType.create("edenring_" + name, RenderSetup.builder(pipeline).withTexture("Sampler0", texture).createRenderSetup());
			ordered = RenderTypes.entityTranslucentEmissive(texture);
		}

		private RenderType get(boolean improvedTransparency) {
			return improvedTransparency ? ordered : plain;
		}
	}

	public static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(EdenSprites::submit);
	}

	private static void submit(LevelRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || !level.dimension().equals(EdenRing.EDEN_RING_KEY)) return;
		PoseStack poseStack = context.poseStack();
		CameraRenderState camera = context.levelState().cameraRenderState;
		boolean improved = context.gameRenderer().useImprovedTransparency();
		float partialTicks = context.levelState().worldPartialTicks;
		int distance = minecraft.options.getEffectiveRenderDistance() << 1 | 1;
		if (minecraft.options.getCloudStatus() != CloudStatus.OFF) {
			CLOUD_GRID.update(level, camera, distance, partialTicks, true);
			if (!CLOUD_GRID.isEmpty()) context.submitNodeCollector().submitCustomGeometry(poseStack, CLOUDS.get(improved), CLOUD_GRID.geometry());
		}
		LIGHTNING_GRID.update(level, camera, distance, partialTicks, false);
		if (!LIGHTNING_GRID.isEmpty()) context.submitNodeCollector().submitCustomGeometry(poseStack, LIGHTNING.get(improved), LIGHTNING_GRID.geometry());
	}
}
