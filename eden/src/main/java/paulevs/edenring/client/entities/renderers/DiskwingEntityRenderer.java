package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.registries.EdenEntitiesRenderers;

public class DiskwingEntityRenderer extends MobRenderer<DiskwingEntity, DiskwingEntityModel> {
	public DiskwingEntityRenderer(EntityRendererProvider.Context context) {
		super(context, new DiskwingEntityModel(context.bakeLayer(EdenEntitiesRenderers.DISKWING_MODEL)), 0.5F);
		this.addLayer(new RenderLayer<DiskwingEntity, DiskwingEntityModel>(this) {
			@Override
			public void render(PoseStack poseStack, MultiBufferSource buffers, int light, DiskwingEntity entity, float walk, float walkSpeed, float partialTicks, float age, float yRot, float xRot) {
				getParentModel().renderToBuffer(poseStack, buffers.getBuffer(RenderType.eyes(entity.getVariant().getGlow())), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(DiskwingEntity entity) {
		return entity.getVariant().getTexture();
	}

	@Override
	protected void scale(DiskwingEntity entity, PoseStack poseStack, float partialTicks) {
		// the original applied the size of the animal twice
		float scale = entity.getAgeScale() * entity.getAgeScale();
		poseStack.scale(scale, scale, scale);
	}
}
