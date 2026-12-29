package paulevs.edenring.blocks.entities.renderers;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.iceandfire.client.render.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.entities.EdenPortalBlockEntity;

public class EdenPortalBlockEntityRenderer implements BlockEntityRenderer<EdenPortalBlockEntity> {
	private static final ResourceLocation PORTAL_RAY_DEEP = EdenRing.makeID("textures/block/portal_ray_deep.png");
	private static final ResourceLocation PORTAL_RAY = EdenRing.makeID("textures/block/portal_ray.png");

	public EdenPortalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(EdenPortalBlockEntity portal, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, Vec3 cameraPosition) {
		SubmitNodeCollector collector = new SubmitNodeCollector(buffers);
		double time = (double) portal.getTicks() + partialTicks;
		float time1 = (float) ((time * 0.025) % 1.0);
		float time2 = (float) ((time * 0.04) % 1.0);
		collector.submitCustomGeometry(poseStack, RenderType.beaconBeam(PORTAL_RAY_DEEP, true), (pose, consumer) -> renderFaces(consumer, pose.pose(), 1.3F + time2, time2 + 0.3F, 0.25F));
		collector.submitCustomGeometry(poseStack, RenderType.beaconBeam(PORTAL_RAY, true), (pose, consumer) -> renderFaces(consumer, pose.pose(), 1.0F + time1, time1, 0.375F));
	}

	/** Every face is drawn from both sides */
	private static void renderFaces(VertexConsumer consumer, Matrix4f matrix, float v1, float v2, float offset) {
		float a = -offset;
		float b = 1.0F + offset;
		float[][] corners = {{b, a}, {b, b}, {a, b}, {a, a}};
		for (int i = 0; i < 4; i++) {
			float[] c1 = corners[i];
			float[] c2 = corners[(i + 1) & 3];
			renderFace(consumer, matrix, c1, c2, 0.0F, 1.0F, v1, v2);
			renderFace(consumer, matrix, c2, c1, 1.0F, 0.0F, v1, v2);
		}
	}

	private static void renderFace(VertexConsumer consumer, Matrix4f matrix, float[] c1, float[] c2, float u1, float u2, float v1, float v2) {
		vertex(consumer, matrix, c1, 0.0F, u1, v1, 0xFFFFFFFF);
		vertex(consumer, matrix, c1, 3.0F, u1, v2, 0x00FFFFFF);
		vertex(consumer, matrix, c2, 3.0F, u2, v2, 0x00FFFFFF);
		vertex(consumer, matrix, c2, 0.0F, u2, v1, 0xFFFFFFFF);
	}

	private static void vertex(VertexConsumer consumer, Matrix4f matrix, float[] corner, float y, float u, float v, int color) {
		consumer.addVertex(matrix, corner[0], y, corner[1]).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0F, 1.0F, 0.0F);
	}

	/** The beam is three blocks high: NeoForge draws only what is in the view, one block by default (its method, not one of the game) */
	public AABB getRenderBoundingBox(EdenPortalBlockEntity entity) {
		BlockPos pos = entity.getBlockPos();
		return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 3, pos.getZ() + 2);
	}
}
