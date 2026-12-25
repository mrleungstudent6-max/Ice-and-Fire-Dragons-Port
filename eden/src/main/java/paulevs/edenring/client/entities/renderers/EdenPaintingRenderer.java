package paulevs.edenring.client.entities.renderers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import paulevs.edenring.client.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.paintings.PaintingInfo;

public class EdenPaintingRenderer extends EntityRenderer<EdenPainting> {
	public EdenPaintingRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	private record State(int color, int light) {}

	@Override
	public ResourceLocation getTextureLocation(EdenPainting painting) {
		return painting.getPainting().getTexture();
	}

	@Override
	public void render(EdenPainting entity, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
		PaintingInfo painting = entity.getPainting();
		int light = 0;
		for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(entity.getBoundingBox().minX + 0.01), Mth.floor(entity.getBoundingBox().minY + 0.01), Mth.floor(entity.getBoundingBox().minZ + 0.01),
			Mth.floor(entity.getBoundingBox().maxX - 0.01), Mth.floor(entity.getBoundingBox().maxY - 0.01), Mth.floor(entity.getBoundingBox().maxZ - 0.01))) {
			int other = LevelRenderer.getLightColor(entity.level(), pos);
			light = LightTexture.pack(Math.max(LightTexture.block(light), LightTexture.block(other)), Math.max(LightTexture.sky(light), LightTexture.sky(other)));
		}
		State state = new State(0xFF000000 | BiomeColors.getAverageGrassColor((ClientLevel) entity.level(), entity.blockPosition()), light);
		SubmitNodeCollector collector = new SubmitNodeCollector(buffers);
		float x = painting.getWidth() / 32.0F;
		float y = painting.getHeight() / 32.0F;
		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getDirection().toYRot()));
		collector.submitCustomGeometry(poseStack, RenderType.entityCutout(painting.getTexture()), (pose, consumer) -> {
			vertex(consumer, pose, state, -x,  y, 1, 0);
			vertex(consumer, pose, state,  x,  y, 0, 0);
			vertex(consumer, pose, state,  x, -y, 0, 1);
			vertex(consumer, pose, state, -x, -y, 1, 1);
		});
		poseStack.popPose();
		super.render(entity, yRot, partialTicks, poseStack, buffers, packedLight);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, State state, float x, float y, float u, float v) {
		consumer.vertex(pose.pose(), x, y, -0.03125F).color(state.color).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(state.light).normal(pose.normal(), 0, 0, -1).endVertex();
	}
}
