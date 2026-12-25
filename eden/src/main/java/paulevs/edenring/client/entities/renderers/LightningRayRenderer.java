package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.entities.LightningRayEntity;

public class LightningRayRenderer extends EntityRenderer<LightningRayEntity, LightningRayRenderer.State> {
	private static final RenderType BEAM = RenderTypes.entityTranslucent(Identifier.withDefaultNamespace("textures/entity/guardian/guardian_beam.png"));
	private static final Vec3 SIDE = new Vec3(1, 0, 0);
	private static final Vec3 UP = new Vec3(0, 1, 0);

	public LightningRayRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	public static class State extends EntityRenderState {
		private Vec3 direction = Vec3.ZERO;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(LightningRayEntity ray, State state, float partialTicks) {
		super.extractRenderState(ray, state, partialTicks);
		state.direction = ray.getDir();
	}

	/** A ray is also seen when only its end is on the screen */
	@Override
	public boolean shouldRender(LightningRayEntity ray, Frustum frustum, double x, double y, double z, float partialTicks) {
		return super.shouldRender(ray, frustum, x, y, z, partialTicks) || frustum.isVisible(new AABB(ray.position(), ray.position().add(ray.getDir())).inflate(0.5));
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		Vec3 axis = state.direction;
		if (axis.lengthSqr() > 0) {
			float time = -state.ageInTicks * 0.75F;
			float dv = (float) axis.length() + time;
			Vec3 side = (axis.x == 0 && axis.z == 0 ? SIDE : axis.cross(UP).normalize()).scale(0.25);
			collector.submitCustomGeometry(poseStack, BEAM, (pose, consumer) -> {
				vertex(consumer, pose, side.scale(-1), 0.0F, time);
				vertex(consumer, pose, axis.subtract(side), 0.0F, dv);
				vertex(consumer, pose, axis.add(side), 0.5F, dv);
				vertex(consumer, pose, side, 0.5F, time);
			});
		}
		super.submit(state, poseStack, collector, camera);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v) {
		consumer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 1, 0);
	}
}
