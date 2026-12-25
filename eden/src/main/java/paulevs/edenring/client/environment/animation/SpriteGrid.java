package paulevs.edenring.client.environment.animation;

import com.mojang.blaze3d.systems.RenderSystem;
import paulevs.edenring.client.environment.EdenFog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import paulevs.edenring.client.SubmitNodeCollector;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FastColor;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.lib.Quaternionf;
import paulevs.edenring.lib.Vector3f;
import paulevs.edenring.lib.Vector4f;
import paulevs.edenring.EdenRing;
import paulevs.edenring.lib.MHelper;
import paulevs.edenring.world.EdenTime;

import java.util.ArrayList;
import java.util.List;

public class SpriteGrid {
	/** The biome is null outside of the mod */
	@FunctionalInterface
	public interface SpriteCount {
		int getCount(@Nullable ResourceKey<Biome> biome, RandomSource random);
	}

	private final SpriteCount spriteCount;
	private final SpriteInitializer initializer;
	
	private final List<List<ChunkPos>> missingChunks = new ArrayList<List<ChunkPos>>(2);
	private final SpriteChunk[][] chunks = new SpriteChunk[128][128];
	private final List<SpriteAnimation> animations = new ArrayList<SpriteAnimation>(256);
	private final RandomSource random = new XoroshiroRandomSource(0);
	private final List<Quad> quads = new ArrayList<Quad>(256);
	
	private ClientLevel lastLevel;
	private int lastDistance = -1;
	private int missingIndex;
	private long lastTicks;
	private int lastX;
	private int lastZ;
	
	private Vector4f fogColor;
	private float fogDelta;
	private float fogStart;
	private float light;
	
	public SpriteGrid(SpriteInitializer initializer, SpriteCount spriteCount) {
		this.initializer = initializer;
		this.spriteCount = spriteCount;
		missingChunks.add(new ArrayList<ChunkPos>(1024));
		missingChunks.add(new ArrayList<ChunkPos>(1024));
	}
	
	/** Collects the sprites to draw, sorted from far to near */
	public void update(ClientLevel level, Camera camera, int distance, float tickDelta, boolean cull) {
		quads.clear();
		ChunkPos pos = new ChunkPos(camera.getBlockPosition());
		if (distance > 127) distance = 127;
		int half = distance >> 1;
		
		List<ChunkPos> missing = missingChunks.get(missingIndex);
		long ticks = level.getGameTime();
		if (ticks >= lastTicks) {
			lastTicks = ticks + 20;
			
			if (!missing.isEmpty()) {
				missingIndex = (missingIndex + 1) & 1;
				List<ChunkPos> missingNew = missingChunks.get(missingIndex);
				
				missing.forEach(p -> {
					if (MHelper.max(Mth.abs(pos.x - p.x), Mth.abs(pos.z - p.z)) >= half) return;
					
					LevelChunk levelChunk = level.getChunk(p.x, p.z);
					if (levelChunk.isEmpty()) {
						missingNew.add(p);
						return;
					}
					
					int dx = p.x & 127;
					int dz = p.z & 127;
					SpriteChunk chunk = chunks[dx][dz];
					
					if (chunk == null || !chunk.isCorrectPos(p.x, p.z)) {
						chunk = initChunk(level, p.x, p.z);
						chunks[dx][dz] = chunk;
					}
					animations.addAll(chunk.getPoints());
				});
				
				sort(camera);
				missing.clear();
			}
		}
		
		if (lastLevel != level || lastX != pos.x || lastZ != pos.z || lastDistance != distance) {
			animations.clear();
			missingChunks.forEach(List::clear);
			missing = missingChunks.get(missingIndex); // the lists may have changed places above
			lastX = pos.x;
			lastZ = pos.z;
			lastDistance = distance;
			
			if (lastLevel != level) {
				lastLevel = level;
				for (short i = 0; i < chunks.length; i++) {
					for (short j = 0; j < chunks[0].length; j++) {
						chunks[i][j] = null;
					}
				}
			}
			
			for (int i = 0; i < distance; i++) {
				int px = pos.x - half + i;
				int dx = px & 127;
				for (int j = 0; j < distance; j++) {
					int pz = pos.z - half + j;
					int dz = pz & 127;
					SpriteChunk chunk = chunks[dx][dz];
					if (chunk == null || !chunk.isCorrectPos(px, pz)) {
						chunk = initChunk(level, px, pz);
						if (chunk == null) {
							missing.add(new ChunkPos(px, pz));
							continue;
						}
						chunks[dx][dz] = chunk;
					}
					animations.addAll(chunk.getPoints());
				}
			}
			
			sort(camera);
		}
		
		if (animations.isEmpty()) return;
		SpriteAnimation animation = animations.get(0);
		
		float max = half * 16F;
		float min = 128F;
		if (max < min) max = min * 1.5F;
		float delta = max - min;
		Vec3 camPos = camera.getPosition();
		
		if (animation.useFogColor()) {
			fogColor = EdenFog.color();
			fogStart = RenderSystem.getShaderFogStart() * animation.fogStartMultiplier();
			float fogEnd = RenderSystem.getShaderFogEnd() * animation.fogEndMultiplier();
			fogDelta = fogEnd - fogStart;
			light = Mth.clamp((float) Math.cos(EdenTime.getTimeOfDay(level) * Math.PI * 2) * 1.1F, 0.2F, 1.0F);
		}
		
		final double time = (double) level.getGameTime() + tickDelta;
		
		animations.forEach(sprite -> {
			sprite.update(time);
			if (sprite.getFrame() < 0 || sprite.getAlpha() < 0.01F || sprite.getScale() < 0.01F) return;
			if (cull) {
				AABB bb = sprite.getBoundingBox();
				if (bb != null && EdenFog.frustum != null && !EdenFog.frustum.isVisible(bb)) return;
			}
			
			BlockPos origin = sprite.getOrigin();
			float x = (float) (origin.getX() - camPos.x);
			float y = (float) (origin.getY() - camPos.y);
			float z = (float) (origin.getZ() - camPos.z);
			
			float length = MHelper.length(x, y, z);
			if (length <= min) return;
			
			float dist = (length - min) / delta;
			dist = Math.abs(dist * 2.0F - 1.0F);
			
			if (sprite.useSqrSqr()) {
				dist *= dist;
			}
			dist = 1.0F - dist * dist;
			
			float a = Mth.clamp(sprite.getAlpha() * dist * 0.75F, 0.0F, 1.0F);
			if (a < 0.01F) return;
			
			int color;
			if (sprite.useFogColor()) {
				float fogMix = (length - fogStart) / fogDelta;
				if (fogMix > 1.0F) fogMix = 1.0F;
				float r = Mth.clamp(Mth.lerp(fogMix, light, fogColor.x() * 1.2F), 0.2F, 1.0F);
				float g = Mth.clamp(Mth.lerp(fogMix, light, fogColor.y() * 1.2F), 0.2F, 1.0F);
				float b = Mth.clamp(Mth.lerp(fogMix, light, fogColor.z() * 1.2F), 0.2F, 1.0F);
				color = color(a, r, g, b);
			}
			else {
				color = color(a, 1.0F, 1.0F, 1.0F);
			}
			
			Vector3f position = new Vector3f(x, y, z);
			sprite.offset(position);
			float v = sprite.getFrame() * sprite.getVSize();
			quads.add(new Quad(position, sprite.getScale(), v, v + sprite.getVSize(), color));
		});
	}
	
	public boolean isEmpty() {
		return quads.isEmpty();
	}
	
	public SubmitNodeCollector.CustomGeometryRenderer geometry() {
		List<Quad> drawn = List.copyOf(quads);
		return (pose, consumer) -> drawn.forEach(quad -> quad.draw(pose, consumer));
	}
	
	/** A square that looks at the camera */
	private record Quad(Vector3f pos, float size, float v1, float v2, int color) {
		private void draw(PoseStack.Pose pose, VertexConsumer consumer) {
			float yaw = (float) (Math.atan2(pos.x, pos.z) + Math.PI);
			float pitch = (float) Math.atan2(pos.y(), Math.sqrt(pos.x * pos.x + pos.z * pos.z));
			Quaternionf rotation = new Quaternionf().rotationY(yaw).rotateX(pitch);
			vertex(pose, consumer, rotation, -size, -size, 0.0F, v2);
			vertex(pose, consumer, rotation,  size, -size, 1.0F, v2);
			vertex(pose, consumer, rotation,  size,  size, 1.0F, v1);
			vertex(pose, consumer, rotation, -size,  size, 0.0F, v1);
		}
		
		private void vertex(PoseStack.Pose pose, VertexConsumer consumer, Quaternionf rotation, float x, float y, float u, float v) {
			Vector3f corner = new Vector3f(x, y, 0.0F).rotate(rotation).add(pos);
			consumer.vertex(pose.pose(), corner.x(), corner.y(), corner.z()).color(color).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
		}
	}
	
	private static int color(float a, float r, float g, float b) {
		return FastColor.ARGB32.color(Mth.floor(a * 255), Mth.floor(r * 255), Mth.floor(g * 255), Mth.floor(b * 255));
	}
	
	private SpriteChunk initChunk(ClientLevel level, int px, int pz) {
		LevelChunk levelChunk = level.getChunk(px, pz);
		if (levelChunk.isEmpty()) return null;
		random.setSeed(MHelper.getSeed(0, px, pz));
		ResourceKey<Biome> biome = levelChunk.getNoiseBiome(px << 2 | 2, 32, pz << 2 | 2).unwrapKey().filter(key -> key.location().getNamespace().equals(EdenRing.MOD_ID)).orElse(null);
		int count = spriteCount.getCount(biome, random);
		return new SpriteChunk(px, pz, random, count, initializer);
	}
	
	private void sort(Camera camera) {
		BlockPos camBlockPos = camera.getBlockPosition();
		animations.sort((c1, c2) -> {
			float d1 = camBlockPos.distManhattan(c1.getOrigin());
			float d2 = camBlockPos.distManhattan(c2.getOrigin());
			return Float.compare(d2, d1);
		});
	}
}
