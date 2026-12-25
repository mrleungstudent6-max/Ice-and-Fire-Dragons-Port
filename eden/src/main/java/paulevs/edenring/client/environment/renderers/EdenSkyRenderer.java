package paulevs.edenring.client.environment.renderers;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.CubicSampler;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import com.mojang.math.Matrix4f;
import paulevs.edenring.lib.Vector3f;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.lib.MHelper;
import paulevs.edenring.world.EdenTime;
import paulevs.edenring.world.MoonInfo;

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
	private static final int MOON_FRAMES = 13;

	private static final MoonInfo[] MOONS = new MoonInfo[8];
	private static VertexBuffer background;
	private static VertexBuffer horizon;
	private static VertexBuffer nebula1;
	private static VertexBuffer nebula2;
	private static VertexBuffer stars;
	private static VertexBuffer sunFade;
	private static VertexBuffer sun;
	private static VertexBuffer rings;
	private static VertexBuffer ringsFront;
	private static VertexBuffer planet;
	private static final VertexBuffer[] moon = new VertexBuffer[MOON_FRAMES];

	private static double playerY;
	private static float dayTime;
	private static Matrix4f projection;

	private EdenSkyRenderer() {}

	private static ResourceLocation texture(String name) {
		return EdenRing.makeID("textures/environment/" + name + ".png");
	}

	/** Takes the place of the sky of the game */
	public static void render(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = context.world();
		FogType fluid = context.camera().getFluidInCamera();
		if (!EdenRingClient.CLIENT_CONFIG.renderSky() || fluid == FogType.POWDER_SNOW || fluid == FogType.LAVA) return;
		if (context.camera().getEntity() instanceof LivingEntity entity && (entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS))) return;
		if (background == null) init();
		float partialTicks = context.tickDelta();
		playerY = minecraft.player == null ? 128 : minecraft.player.position().y;
		dayTime = EdenTime.getTimeOfDay(level);
		projection = context.projectionMatrix();
		PoseStack poseStack = new PoseStack();
		poseStack.mulPoseMatrix(context.matrixStack().last().pose());
		RenderSystem.depthMask(false);
		RenderSystem.disableDepthTest();
		RenderSystem.disableCull();
		collect(getSkyColor(level, partialTicks), poseStack);
		VertexBuffer.unbind();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
	}

	/** The colour of the biome by day and night; rain and thunder do not change it */
	private static Vec3 getSkyColor(ClientLevel level, float partialTicks) {
		Vec3 pos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
		Vec3 color = CubicSampler.gaussianSampleVec3(pos, (x, y, z) -> Vec3.fromRGB24(level.getBiomeManager().getNoiseBiomeAtQuart(x, y, z).value().getSkyColor()));
		return color.scale(Mth.clamp(Mth.cos(level.getTimeOfDay(partialTicks) * Mth.TWO_PI) * 2.0F + 0.5F, 0.0F, 1.0F));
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
			buffer.vertex(-130.0F, 0.001F,   0.0F).uv(0.0F, 0.5F).endVertex();
			buffer.vertex( 130.0F, 0.001F,   0.0F).uv(1.0F, 0.5F).endVertex();
			buffer.vertex( 130.0F, 0.001F, 130.0F).uv(1.0F, 1.0F).endVertex();
			buffer.vertex(-130.0F, 0.001F, 130.0F).uv(0.0F, 1.0F).endVertex();
		});
		planet = build(buffer -> makeVertical(buffer, 140, 0.0F, 1.0F));
		for (int frame = 0; frame < MOON_FRAMES; frame++) {
			float v0 = frame / 12F;
			moon[frame] = build(buffer -> makeVertical(buffer, 1, v0, v0 + 0.083F));
		}

		RandomSource random = new XoroshiroRandomSource(0);
		for (int i = 0; i < MOONS.length; i++) {
			MOONS[i] = new MoonInfo(random);
		}
	}

	private static void collect(Vec3 skyColor, PoseStack poseStack) {
		double py = playerY;
		float angle = Mth.clamp((float) (py - 128) * 0.0006F, -0.03F, 0.03F);
		float skyBlend = Mth.clamp((float) Math.abs(py - 128) * 0.006F, 0.0F, 1.0F);
		if (py < 0) py = Mth.clamp(-py * 0.05, 0, 1);
		else if (py < 256) py = 0;
		else py = Mth.clamp((py - 256) * 0.05, 0, 1);

		float skyR = Mth.lerp(skyBlend, (float) skyColor.x * 0.5F, 0);
		float skyG = Mth.lerp(skyBlend, (float) skyColor.y * 0.5F, 0);
		float skyB = Mth.lerp(skyBlend, (float) skyColor.z * 0.5F, 0);

		draw(Blend.BACKGROUND, null, background, poseStack, skyR, skyG, skyB, 1.0F);

		// Nebulas and stars
		poseStack.pushPose();
		poseStack.mulPose(com.mojang.math.Vector3f.XP.rotation(-0.4F));
		poseStack.mulPose(com.mojang.math.Vector3f.YP.rotation((float) Math.PI * 0.5F - dayTime * (float) Math.PI * 2.0F));
		draw(Blend.TRANSLUCENT, STARS, stars, poseStack, 1.0F, 1.0F, 1.0F, skyBlend * 0.25F + 0.75F);
		float nebulaBlend = skyBlend * 0.75F + 0.25F;
		draw(Blend.TRANSLUCENT, NEBULA1, nebula1, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend * 0.15F);
		draw(Blend.TRANSLUCENT, NEBULA2, nebula2, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend * 0.15F);
		draw(Blend.TRANSLUCENT, HORIZON, horizon, poseStack, 1.0F, 1.0F, 1.0F, nebulaBlend);

		// Sun
		poseStack.mulPose(com.mojang.math.Vector3f.ZP.rotation((float) Math.PI * 0.5F));
		draw(Blend.TRANSLUCENT, SUN_FADE, sunFade, poseStack, skyR, skyG, skyB, 1.0F);
		float color = Mth.clamp((float) Math.cos(dayTime * Math.PI * 2) * 1.1F, 0.3F, 1.0F);
		draw(Blend.ADDITIVE, SUN, sun, poseStack, 1.0F, color, color, 1.0F);
		poseStack.popPose();

		// Rings, behind the planet
		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		poseStack.mulPose(com.mojang.math.Vector3f.XP.rotation(angle));
		draw(Blend.TRANSLUCENT, RINGS_SOFT_TEXTURE, rings, poseStack, 1.0F, 1.0F, 1.0F, 1.0F);
		poseStack.popPose();

		renderMoons(poseStack, false);

		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		draw(Blend.TRANSLUCENT, PLANET_TEXTURE, planet, poseStack, 1.0F, 1.0F, 1.0F, 1.0F);
		poseStack.popPose();

		renderMoons(poseStack, true);

		// Rings, in front of the planet
		if (py > 0) {
			poseStack.pushPose();
			poseStack.translate(0, 0, -100);
			poseStack.mulPose(com.mojang.math.Vector3f.XP.rotation(angle));
			draw(Blend.TRANSLUCENT, RINGS_TEXTURE, ringsFront, poseStack, 1.0F, 1.0F, 1.0F, py > 0.5F ? 0.5F : (float) py);
			poseStack.popPose();
		}
	}

	private static void renderMoons(PoseStack poseStack, boolean front) {
		int frame = Mth.clamp((int) (dayTime * 12 + 0.5F), 0, MOON_FRAMES - 1);
		for (MoonInfo info : MOONS) {
			double position = info.orbitState + dayTime * info.speed;
			float offset2 = (float) Math.cos(position);
			if (front != offset2 >= 0) continue;
			float offset1 = (float) Math.sin(position);
			poseStack.pushPose();
			poseStack.translate(offset1 * (70 + info.orbitRadius), offset1 * info.orbitAngle, offset2 * info.orbitRadius - 100);
			poseStack.scale(info.size, info.size, info.size);
			Vector3f color = info.color;
			draw(Blend.TRANSLUCENT, MOON_TEXTURE, moon[frame], poseStack, color.x(), color.y(), color.z(), 1.0F);
			poseStack.popPose();
		}
	}

	private enum Blend { BACKGROUND, TRANSLUCENT, ADDITIVE }

	private static void draw(Blend blend, ResourceLocation texture, VertexBuffer buffer, PoseStack poseStack, float r, float g, float b, float a) {
		if (blend == Blend.BACKGROUND) RenderSystem.disableBlend();
		else RenderSystem.enableBlend();
		if (blend == Blend.ADDITIVE) RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		else RenderSystem.defaultBlendFunc();
		if (texture != null) RenderSystem.setShaderTexture(0, texture);
		RenderSystem.setShaderColor(r, g, b, a);
		buffer.bind();
		buffer.drawWithShader(poseStack.last().pose(), projection, texture == null ? GameRenderer.getPositionColorShader() : GameRenderer.getPositionTexShader());
	}

	private static VertexBuffer build(Consumer<BufferBuilder> maker) {
		return build(DefaultVertexFormat.POSITION_TEX, maker);
	}

	private static VertexBuffer build(VertexFormat format, Consumer<BufferBuilder> maker) {
		BufferBuilder builder = Tesselator.getInstance().getBuilder();
		builder.begin(VertexFormat.Mode.QUADS, format);
		maker.accept(builder);
		VertexBuffer buffer = new VertexBuffer();
		buffer.bind();
		buffer.upload(builder.end());
		return buffer;
	}

	private static void makeCube(BufferBuilder buffer) {
		float s = 100.0F;
		for (int side = -1; side <= 1; side += 2) {
			float d = side * s;
			buffer.vertex(-s, -s, d).color(-1).endVertex();
			buffer.vertex( s, -s, d).color(-1).endVertex();
			buffer.vertex( s,  s, d).color(-1).endVertex();
			buffer.vertex(-s,  s, d).color(-1).endVertex();

			buffer.vertex(-s, d, -s).color(-1).endVertex();
			buffer.vertex( s, d, -s).color(-1).endVertex();
			buffer.vertex( s, d,  s).color(-1).endVertex();
			buffer.vertex(-s, d,  s).color(-1).endVertex();

			buffer.vertex(d, -s, -s).color(-1).endVertex();
			buffer.vertex(d,  s, -s).color(-1).endVertex();
			buffer.vertex(d,  s,  s).color(-1).endVertex();
			buffer.vertex(d, -s,  s).color(-1).endVertex();
		}
	}

	private static void makeHorizontal(BufferBuilder buffer, float size, float y) {
		buffer.vertex(-size, y, -size).uv(0.0F, 0.0F).endVertex();
		buffer.vertex( size, y, -size).uv(1.0F, 0.0F).endVertex();
		buffer.vertex( size, y,  size).uv(1.0F, 1.0F).endVertex();
		buffer.vertex(-size, y,  size).uv(0.0F, 1.0F).endVertex();
	}

	private static void makeVertical(BufferBuilder buffer, float size, float v0, float v1) {
		buffer.vertex(-size,  size, 0.0F).uv(0.0F, v0).endVertex();
		buffer.vertex( size,  size, 0.0F).uv(1.0F, v0).endVertex();
		buffer.vertex( size, -size, 0.0F).uv(1.0F, v1).endVertex();
		buffer.vertex(-size, -size, 0.0F).uv(0.0F, v1).endVertex();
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

			buffer.vertex((float) px1, (float) -height, (float) pz1).uv(u0, 0).endVertex();
			buffer.vertex((float) px1, (float) height, (float) pz1).uv(u0, 1).endVertex();
			buffer.vertex((float) px2, (float) height, (float) pz2).uv(u1, 1).endVertex();
			buffer.vertex((float) px2, (float) -height, (float) pz2).uv(u1, 0).endVertex();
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
					buffer.vertex((float) (j + af), (float) (k + ad), (float) (l + ah)).uv(texU, texV).endVertex();
				}
			}
		}
	}}
