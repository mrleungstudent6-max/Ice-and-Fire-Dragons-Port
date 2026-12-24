package com.github.alexthe666.iceandfire.client.render.entity.layer;

import net.minecraft.client.renderer.MultiBufferSource;
import com.github.alexthe666.iceandfire.client.render.entity.IafMobRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.vladeezyy.rampart.client.render.RampartLivingRenderState;
import net.minecraft.client.model.EntityModel;
import com.github.alexthe666.iceandfire.client.render.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;

/**
 * A layer of a mob drawn with a Citadel-style model (26.x): the render state carries the entity (Rampart's pose), so
 * the layer reads the entity as the 1.21.1 layers did, and draws by submitting to the collector.
 */
public abstract class IafEntityLayer<T extends LivingEntity, S extends RampartLivingRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

	protected IafEntityLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	@SuppressWarnings("unchecked")
	public final void render(PoseStack poseStack, MultiBufferSource buffers, int light, S state, float yRot, float xRot) {
		if (state.pose.entity != null) {
			this.submit(poseStack, new SubmitNodeCollector(buffers), light, state, (T) state.pose.entity);
		}
	}

	protected abstract void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, T entity);

	/**
	 * The parent model holds this entity's pose already: 1.21.8 poses and draws the body, then calls the layers (1.21.9
	 * and later pose it when it is drawn, after the layers ran).
	 */
	protected void poseParent(S state) {
	}

	/** The parent model again, in the pose it was drawn with, with another render type; {@code order} is the order of the calls */
	protected void submitParent(PoseStack poseStack, SubmitNodeCollector collector, S state, RenderType type, int light, int overlay, int color, int order) {
		this.getParentModel().renderToBuffer(poseStack, collector.buffers().getBuffer(type), light, overlay, color);
	}

	protected void submitParent(PoseStack poseStack, SubmitNodeCollector collector, S state, RenderType type, int light) {
		this.submitParent(poseStack, collector, state, type, light, OverlayTexture.NO_OVERLAY, -1, 1);
	}
}
