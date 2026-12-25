package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import paulevs.edenring.client.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.entities.LightningRayEntity;

public class LightningRayRenderer extends EntityRenderer<LightningRayEntity> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/guardian_beam.png");
	private static final RenderType BEAM = RenderType.entityTranslucent(TEXTURE);
	private static final Vec3 SIDE = new Vec3(1, 0, 0);
	private static final Vec3 UP = new Vec3(0, 1, 0);

	public LightningRayRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(LightningRayEntity ray) {
		return TEXTURE;
	}

	/** A ray is also seen when only its end is on the screen */
	@Override
	public boolean shouldRender(LightningRayEntity ray, Frustum frustum, double x, double y, double z) {
		return super.shouldRender(ray, frustum, x, y, z) || frustum.isVisible(new AABB(ray.position(), ray.position().add(ray.getDir())).inflate(0.5));
	}

	@Override
	public void render(LightningRayEntity ray, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
		SubmitNodeCollector collector = new SubmitNodeCollector(buffers);
		Vec3 axis = ray.getDir() == null ? Vec3.ZERO : ray.getDir();
		if (axis.lengthSqr() > 0) {
			float time = -(ray.tickCount + partialTicks) * 0.75F;
			float dv = (float) axis.length() + time;
			Vec3 side = (axis.x == 0 && axis.z == 0 ? SIDE : axis.cross(UP).normalize()).scale(0.25);
			collector.submitCustomGeometry(poseStack, BEAM, (pose, consumer) -> {
				vertex(consumer, pose, side.scale(-1), 0.0F, time);
				vertex(consumer, pose, axis.subtract(side), 0.0F, dv);
				vertex(consumer, pose, axis.add(side), 0.5F, dv);
				vertex(consumer, pose, side, 0.5F, time);
			});
		}
		super.render(ray, yRot, partialTicks, poseStack, buffers, light);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v) {
		consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 1, 0);
	}
}
