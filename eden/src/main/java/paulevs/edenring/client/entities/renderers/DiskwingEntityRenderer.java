package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.registries.EdenEntitiesRenderers;

public class DiskwingEntityRenderer extends MobRenderer<DiskwingEntity, DiskwingRenderState, DiskwingEntityModel> {
	public DiskwingEntityRenderer(EntityRendererProvider.Context context) {
		super(context, new DiskwingEntityModel(context.bakeLayer(EdenEntitiesRenderers.DISKWING_MODEL)), 0.5F);
		this.addLayer(new RenderLayer<DiskwingRenderState, DiskwingEntityModel>(this) {
			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DiskwingRenderState state, float yRot, float xRot) {
				collector.order(1).submitModel(getParentModel(), state, poseStack, RenderTypes.eyes(state.variant.getGlow()), light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
			}
		});
	}

	@Override
	public Identifier getTextureLocation(DiskwingRenderState state) {
		return state.variant.getTexture();
	}

	@Override
	public DiskwingRenderState createRenderState() {
		return new DiskwingRenderState();
	}

	@Override
	public void extractRenderState(DiskwingEntity entity, DiskwingRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.variant = entity.getVariant();
		state.verticalSpeed = (float) entity.getDeltaMovement().y;
	}

	@Override
	protected void scale(DiskwingRenderState state, PoseStack poseStack) {
		// the original applied the size of the animal twice
		float scale = state.ageScale * state.ageScale;
		poseStack.scale(scale, scale, scale);
	}
}
