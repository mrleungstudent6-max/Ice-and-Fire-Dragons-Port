package paulevs.edenring.client.environment.renderers;

import net.minecraft.util.CubicSampler;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.function.Supplier;
import java.util.ArrayList;
import com.mojang.blaze3d.shaders.UniformType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.lib.MHelper;
import paulevs.edenring.world.EdenTime;
import paulevs.edenring.world.MoonInfo;

import java.util.List;
import java.util.function.Consumer;

/** The sky of the Eden Ring: stars, nebulas, the sun, the planet with its rings and eight moons */
public final class EdenSkyRenderer {
	private static final ResourceLocation PLANET_TEXTURE = texture("planet");
	private static final ResourceLocation MOON_TEXTURE = texture("moon");
	private static final ResourceLocation RINGS_SOFT_TEXTURE = texture("rings_soft");
	private static final ResourceLocation RINGS_TEXTURE = texture("rings");
	private static final ResourceLocation HORIZON = texture("horizon");
	private static final ResourceLocation NEBULA1 = texture("nebula_1");
	private static final ResourceLocation NEBULA2 = texture("nebula_2");
	private static final ResourceLocation STARS = texture("stars");
	private static final ResourceLocation SUN_FADE = texture("sun_fade");
	private static final ResourceLocation SUN = texture("sun");
	private static final List<ResourceLocation> TEXTURES = List.of(HORIZON, NEBULA1, NEBULA2, STARS, SUN_FADE, SUN, RINGS_SOFT_TEXTURE, RINGS_TEXTURE, PLANET_TEXTURE, MOON_TEXTURE);
	private static final int MOON_FRAMES = 13;

	private static final RenderPipeline BACKGROUND = pipeline("sky_background", "core/position_color", DefaultVertexFormat.POSITION_COLOR, null);
	private static final RenderPipeline TRANSLUCENT = pipeline("sky_translucent", "core/position_tex", DefaultVertexFormat.POSITION_TEX, BlendFunction.TRANSLUCENT);
	private static final RenderPipeline ADDITIVE = pipeline("sky_additive", "core/position_tex", DefaultVertexFormat.POSITION_TEX, BlendFunction.OVERLAY);

	private static final MoonInfo[] MOONS = new MoonInfo[8];
	private static Buffer background;
	private static Buffer horizon;
	private static Buffer nebula1;
	private static Buffer nebula2;
	private static Buffer stars;
	private static Buffer sunFade;
	private static Buffer sun;
	private static Buffer rings;
	private static Buffer ringsFront;
	private static Buffer planet;
	private static Buffer moon;

	private static int maxIndices;
	private static boolean active;
	private static double playerY;
	private static float dayTime;

	private EdenSkyRenderer() {}

	private record Buffer(GpuBuffer vertices, int indices) {}

	private static ResourceLocation texture(String name) {
		return EdenRing.makeID("textures/environment/" + name + ".png");
	}

	private static RenderPipeline pipeline(String name, String shader, VertexFormat format, BlendFunction blend) {
		RenderPipeline.Builder builder = RenderPipeline.builder()
			.withLocation(EdenRing.makeID("pipeline/" + name))
			.withUniform("ProjMat", UniformType.MATRIX4X4)
			.withUniform("ModelViewMat", UniformType.MATRIX4X4)
			.withUniform("ColorModulator", UniformType.VEC4)
			.withVertexShader(shader)
			.withFragmentShader(shader)
			.withVertexFormat(format, VertexFormat.Mode.QUADS)
			.withCull(false)
			.withDepthWrite(false)
			.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
		if (blend != null) builder.withBlend(blend).withSampler("Sampler0");
		return builder.build();
	}

	public static void extract(ClientLevel level, float partialTicks) {
		active = level.dimension().equals(EdenRing.EDEN_RING_KEY);
		if (!active) return;
		Minecraft minecraft = Minecraft.getInstance();
		playerY = minecraft.player == null ? 128 : minecraft.player.position().y;
		dayTime = EdenTime.getTimeOfDay(level);
		prepare(minecraft);
	}

	/** Everything that goes to the GPU, before the render pass of the sky is open: nothing can be uploaded in there */
	private static void prepare(Minecraft minecraft) {
		if (!EdenRingClient.CLIENT_CONFIG.renderSky()) return;
		if (background == null) init();
		RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).getBuffer(maxIndices);
		// also after a resource reload, which drops them
		for (ResourceLocation texture : TEXTURES) minecraft.getTextureManager().getTexture(texture);
	}

	/** The colour of the biome by day and night; rain and thunder do not change it */
	public static int getSkyColor(ClientLevel level, float partialTicks) {
		Vec3 pos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
		Vec3 color = CubicSampler.gaussianSampleVec3(pos, (x, y, z) -> Vec3.fromRGB24(level.getBiomeManager().getNoiseBiomeAtQuart(x, y, z).value().getSkyColor()));
		return ARGB.color(color.scale(Math.clamp(Mth.cos(level.getTimeOfDay(partialTicks) * Mth.TWO_PI) * 2.0F + 0.5F, 0.0F, 1.0F)));
	}

	public static boolean isActive() {
		return active;
	}

	private static void init() {
		background = build(DefaultVertexFormat.POSITION_COLOR, EdenSkyRenderer::makeCube);
		horizon = build(buffer -> makeCylinder(buffer, 16, 30, 100));
		nebula1 = build(buffer -> makeStars(buffer, 20, 60, 10, 1, 235));
		nebula2 = build(buffer -> makeStars(buffer, 20, 60, 10, 1, 352));
		stars = build(buffer -> makeStars(buffer, 0.125, 0.875, 5000, 4, 41315));
		sunFade = build(buffer -> makeHorizontal(buffer, 80, 100));
		sun = build(buffer -> makeHorizontal(buffer, 30, 100));
		rings = build(buffer -> makeHorizontal(buffer, 130, 0));
		ringsFront = build(buffer -> {
			buffer.addVertex(-130.0F, 0.001F,   0.0F).setUv(0.0F, 0.5F);
			buffer.addVertex( 130.0F, 0.001F,   0.0F).setUv(1.0F, 0.5F);
			buffer.addVertex( 130.0F, 0.001F, 130.0F).setUv(1.0F, 1.0F);
			buffer.addVertex(-130.0F, 0.001F, 130.0F).setUv(0.0F, 1.0F);
		});
		planet = build(buffer -> makeVertical(buffer, 140, 0.0F, 1.0F));
		moon = build(buffer -> {
			for (int frame = 0; frame < MOON_FRAMES; frame++) {
				float v0 = frame / 12F;
				makeVertical(buffer, 1, v0, v0 + 0.083F);
			}
		});

		RandomSource random = new XoroshiroRandomSource(0);
		for (int i = 0; i < MOONS.length; i++) {
			MOONS[i] = new MoonInfo(random);
		}
	}

	/** Nothing can be uploaded while a pass is open, the transforms neither: first collect, then draw */
	public static void render(int skyColor, Supplier<RenderPass> open) {
		DRAWS.clear();
		collect(skyColor);
		if (DRAWS.isEmpty()) return;
		try (RenderPass pass = open.get()) {
			DRAWS.forEach(draw -> draw(pass, draw));
		}
	}

	private static void collect(int skyColor) {
		if (!EdenRingClient.CLIENT_CONFIG.renderSky() || background == null) return;

		double py = playerY;
		float angle = Math.clamp((float) (py - 128) * 0.0006F, -0.03F, 0.03F);
		float skyBlend = Math.clamp((float) Math.abs(py - 128) * 0.006F, 0.0F, 1.0F);
		if (py < 0) py = Math.clamp(-py * 0.05, 0, 1);
		else if (py < 256) py = 0;
		else py = Math.clamp((py - 256) * 0.05, 0, 1);

		float skyR = Mth.lerp(skyBlend, ARGB.redFloat(skyColor) * 0.5F, 0);
		float skyG = Mth.lerp(skyBlend, ARGB.greenFloat(skyColor) * 0.5F, 0);
		float skyB = Mth.lerp(skyBlend, ARGB.blueFloat(skyColor) * 0.5F, 0);

		PoseStack poseStack = new PoseStack();
		draw(BACKGROUND, null, background, poseStack, skyR, skyG, skyB, 1.0F);

		// Nebulas and stars
		poseStack.pushPose();
		poseStack.mulPose(Axis.XP.rotation(-0.4F));
		poseStack.mulPose(Axis.YP.rotation((float) Math.PI * 0.5F - dayTime * (float) Math.PI * 2.0F));
		draw(TRANSLUCENT, STARS, stars, poseStack, 1.0F, 1.0F, 1.0F, skyBlend * 0.25F + 0.75F);
		float nebulaBlend = skyBlend * 0.75F + 0.25F;
		draw(TRANSLUCENT, NEBULA1, nebula1, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend * 0.15F);
		draw(TRANSLUCENT, NEBULA2, nebula2, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend * 0.15F);
		draw(TRANSLUCENT, HORIZON, horizon, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend);

		// Sun
		poseStack.mulPose(Axis.ZP.rotation((float) Math.PI * 0.5F));
		draw(TRANSLUCENT, SUN_FADE, sunFade, poseStack, skyR, skyG, skyB, 1.0F);
		float color = Math.clamp((float) Math.cos(dayTime * Math.PI * 2) * 1.1F, 0.3F, 1.0F);
		draw(ADDITIVE, SUN, sun, poseStack, 1.0F, color, color, 1.0F);
		poseStack.popPose();

		// Rings, behind the planet
		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		poseStack.mulPose(Axis.XP.rotation(angle));
		draw(TRANSLUCENT, RINGS_SOFT_TEXTURE, rings, poseStack, 1.0F, 1.0F, 1.0F, 1.0F);
		poseStack.popPose();

		renderMoons(poseStack, false);

		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		draw(TRANSLUCENT, PLANET_TEXTURE, planet, poseStack, 1.0F, 1.0F, 1.0F, 1.0F);
		poseStack.popPose();

		renderMoons(poseStack, true);

		// Rings, in front of the planet
		if (py > 0) {
			poseStack.pushPose();
			poseStack.translate(0, 0, -100);
			poseStack.mulPose(Axis.XP.rotation(angle));
			draw(TRANSLUCENT, RINGS_TEXTURE, ringsFront, poseStack, 1.0F, 1.0F, 1.0F, py > 0.5F ? 0.5F : (float) py);
			poseStack.popPose();
		}
	}

	private static void renderMoons(PoseStack poseStack, boolean front) {
		int frame = Math.clamp((int) (dayTime * 12 + 0.5F), 0, MOON_FRAMES - 1);
		for (MoonInfo info : MOONS) {
			double position = info.orbitState + dayTime * info.speed;
			float offset2 = (float) Math.cos(position);
			if (front != offset2 >= 0) continue;
			float offset1 = (float) Math.sin(position);
			poseStack.pushPose();
			poseStack.translate(offset1 * (70 + info.orbitRadius), offset1 * info.orbitAngle, offset2 * info.orbitRadius - 100);
			poseStack.scale(info.size, info.size, info.size);
			Vector3f color = info.color;
			draw(TRANSLUCENT, MOON_TEXTURE, moon, frame * 6, 6, poseStack, color.x(), color.y(), color.z(), 1.0F);
			poseStack.popPose();
		}
	}

	private static void draw(RenderPipeline pipeline, ResourceLocation texture, Buffer buffer, PoseStack poseStack, float r, float g, float b, float a) {
		draw(pipeline, texture, buffer, 0, buffer.indices, poseStack, r, g, b, a);
	}

	private static void draw(RenderPipeline pipeline, ResourceLocation texture, Buffer buffer, int firstIndex, int indices, PoseStack poseStack, float r, float g, float b, float a) {
		RenderSystem.AutoStorageIndexBuffer quads = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		GpuBuffer indexBuffer = quads.getBuffer(firstIndex + indices);
		Matrix4f matrix = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose());
		DRAWS.add(new Draw(pipeline, matrix, new Vector4f(r, g, b, a), texture, buffer.vertices, indexBuffer, quads.type(), firstIndex, indices));
	}

	private record Draw(RenderPipeline pipeline, Matrix4f matrix, Vector4f color, ResourceLocation texture, GpuBuffer vertices, GpuBuffer indexBuffer, VertexFormat.IndexType indexType, int firstIndex, int indices) {}

	private static final List<Draw> DRAWS = new ArrayList<>();

	private static void draw(RenderPass pass, Draw draw) {
		pass.setPipeline(draw.pipeline);
		// the game sets its own uniforms at each draw, from these
		RenderSystem.getModelViewStack().pushMatrix();
		RenderSystem.getModelViewStack().set(draw.matrix);
		RenderSystem.setShaderColor(draw.color.x, draw.color.y, draw.color.z, draw.color.w);
		if (draw.texture != null) {
			AbstractTexture handle = Minecraft.getInstance().getTextureManager().getTexture(draw.texture);
			pass.bindSampler("Sampler0", handle.getTexture());
		}
		pass.setVertexBuffer(0, draw.vertices);
		pass.setIndexBuffer(draw.indexBuffer, draw.indexType);
		pass.drawIndexed(draw.firstIndex, draw.indices);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.getModelViewStack().popMatrix();
	}

	private static Buffer build(Consumer<BufferBuilder> maker) {
		return build(DefaultVertexFormat.POSITION_TEX, maker);
	}

	private static Buffer build(VertexFormat format, Consumer<BufferBuilder> maker) {
		try (ByteBufferBuilder bytes = new ByteBufferBuilder(4096)) {
			BufferBuilder builder = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, format);
			maker.accept(builder);
			try (MeshData mesh = builder.buildOrThrow()) {
				maxIndices = Math.max(maxIndices, mesh.drawState().indexCount());
				return new Buffer(RenderSystem.getDevice().createBuffer(() -> "Eden Ring sky", BufferType.VERTICES, BufferUsage.STATIC_WRITE, mesh.vertexBuffer()), mesh.drawState().indexCount());
			}
		}
	}

	private static void makeCube(BufferBuilder buffer) {
		float s = 100.0F;
		for (int side = -1; side <= 1; side += 2) {
			float d = side * s;
			buffer.addVertex(-s, -s, d).setColor(-1);
			buffer.addVertex( s, -s, d).setColor(-1);
			buffer.addVertex( s,  s, d).setColor(-1);
			buffer.addVertex(-s,  s, d).setColor(-1);

			buffer.addVertex(-s, d, -s).setColor(-1);
			buffer.addVertex( s, d, -s).setColor(-1);
			buffer.addVertex( s, d,  s).setColor(-1);
			buffer.addVertex(-s, d,  s).setColor(-1);

			buffer.addVertex(d, -s, -s).setColor(-1);
			buffer.addVertex(d,  s, -s).setColor(-1);
			buffer.addVertex(d,  s,  s).setColor(-1);
			buffer.addVertex(d, -s,  s).setColor(-1);
		}
	}

	private static void makeHorizontal(BufferBuilder buffer, float size, float y) {
		buffer.addVertex(-size, y, -size).setUv(0.0F, 0.0F);
		buffer.addVertex( size, y, -size).setUv(1.0F, 0.0F);
		buffer.addVertex( size, y,  size).setUv(1.0F, 1.0F);
		buffer.addVertex(-size, y,  size).setUv(0.0F, 1.0F);
	}

	private static void makeVertical(BufferBuilder buffer, float size, float v0, float v1) {
		buffer.addVertex(-size,  size, 0.0F).setUv(0.0F, v0);
		buffer.addVertex( size,  size, 0.0F).setUv(1.0F, v0);
		buffer.addVertex( size, -size, 0.0F).setUv(1.0F, v1);
		buffer.addVertex(-size, -size, 0.0F).setUv(0.0F, v1);
	}

	private static void makeCylinder(BufferBuilder buffer, int segments, double height, double radius) {
		for (int i = 0; i < segments; i++) {
			double a1 = (double) i * Math.PI * 2.0 / (double) segments;
			double a2 = (double) (i + 1) * Math.PI * 2.0 / (double) segments;
			double px1 = Math.sin(a1) * radius;
			double pz1 = Math.cos(a1) * radius;
			double px2 = Math.sin(a2) * radius;
			double pz2 = Math.cos(a2) * radius;

			float u0 = (float) i / (float) segments;
			float u1 = (float) (i + 1) / (float) segments;

			buffer.addVertex((float) px1, (float) -height, (float) pz1).setUv(u0, 0);
			buffer.addVertex((float) px1, (float) height, (float) pz1).setUv(u0, 1);
			buffer.addVertex((float) px2, (float) height, (float) pz2).setUv(u1, 1);
			buffer.addVertex((float) px2, (float) -height, (float) pz2).setUv(u1, 0);
		}
	}
	private static void makeStars(BufferBuilder buffer, double minSize, double maxSize, int count, int verticalCount, long seed) {
		RandomSource random = new XoroshiroRandomSource(seed);

		for (int i = 0; i < count; ++i) {
			double posX = random.nextDouble() * 2.0 - 1.0;
			double posY = random.nextDouble() * 2.0 - 1.0;
			double posZ = random.nextDouble() * 2.0 - 1.0;
			double size = MHelper.randRange(minSize, maxSize, random);
			double length = posX * posX + posY * posY + posZ * posZ;
			if (length < 1.0 && length > 0.001) {
				length = 1.0 / Math.sqrt(length);
				posX *= length;
				posY *= length;
				posZ *= length;
				double j = posX * 100.0;
				double k = posY * 100.0;
				double l = posZ * 100.0;
				double m = Math.atan2(posX, posZ);
				double n = Math.sin(m);
				double o = Math.cos(m);
				double p = Math.atan2(Math.sqrt(posX * posX + posZ * posZ), posY);
				double q = Math.sin(p);
				double r = Math.cos(p);
				double s = random.nextDouble() * Math.PI * 2.0;
				double t = Math.sin(s);
				double u = Math.cos(s);
				
				int pos = 0;
				float minV = verticalCount < 2 ? 0 : (float) random.nextInt(verticalCount) / verticalCount;
				for (int v = 0; v < 4; ++v) {
					double x = (double) ((v & 2) - 1) * size;
					double y = (double) ((v + 1 & 2) - 1) * size;
					double aa = x * u - y * t;
					double ab = y * u + x * t;
					double ad = aa * q + 0.0 * r;
					double ae = 0.0 * q - aa * r;
					double af = ae * n - ab * o;
					double ah = ab * n + ae * o;
					float texU = (pos >> 1) & 1;
					float texV = (float) (((pos + 1) >> 1) & 1) / verticalCount + minV;
					pos++;
					buffer.addVertex((float) (j + af), (float) (k + ad), (float) (l + ah)).setUv(texU, texV);
				}
			}
		}
	}}
