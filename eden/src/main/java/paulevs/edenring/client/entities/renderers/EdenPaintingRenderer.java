package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.paintings.PaintingInfo;

public class EdenPaintingRenderer extends EntityRenderer<EdenPainting, EdenPaintingRenderer.State> {
	public EdenPaintingRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	public static class State extends EntityRenderState {
		private PaintingInfo painting;
		private float yRot;
		private int color = -1;
		private int light;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EdenPainting entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.painting = entity.getPainting();
		state.yRot = entity.getDirection().toYRot();
		int light = 0;
		AABB box = entity.getBoundingBox().deflate(0.01);
		for (BlockPos pos : BlockPos.betweenClosed(box)) {
			light = LightCoordsUtil.max(light, LevelRenderer.getLightCoords(entity.level(), pos));
		}
		state.light = light;
		state.color = 0xFF000000 | BiomeColors.getAverageGrassColor((ClientLevel) entity.level(), entity.blockPosition());
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		float x = state.painting.getWidth() / 32.0F;
		float y = state.painting.getHeight() / 32.0F;
		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.painting.getTexture()), (pose, consumer) -> {
			vertex(consumer, pose, state, -x,  y, 1, 0);
			vertex(consumer, pose, state,  x,  y, 0, 0);
			vertex(consumer, pose, state,  x, -y, 0, 1);
			vertex(consumer, pose, state, -x, -y, 1, 1);
		});
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, State state, float x, float y, float u, float v) {
		consumer.addVertex(pose, x, y, -0.03125F).setColor(state.color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.light).setNormal(pose, 0, 0, -1);
	}
}
