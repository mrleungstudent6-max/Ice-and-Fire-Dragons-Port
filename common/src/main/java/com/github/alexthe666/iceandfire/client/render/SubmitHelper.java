package com.github.alexthe666.iceandfire.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Draws items and blocks from renderers and layers (1.21.11): the stack is resolved into a render state that
 * this helper reuses, and submitted at once (submitting copies what the frame needs, so the state can be reused).
 * One helper per renderer or layer; the render thread is the only user.
 */
public final class SubmitHelper {
	/** The state for a Citadel-style model posed by hand (never changed): drawing it only copies the current pose */
	public static final EntityRenderState NO_STATE = new EntityRenderState();
	private final IafItemState itemState = new IafItemState();

	private SubmitHelper() {
	}

	public SubmitHelper(EntityRendererProvider.Context context) {
	}

	/** A helper for code without a renderer context (block entity renderers, events) */
	public static SubmitHelper fromGame() {
		return new SubmitHelper();
	}

	/** An item as {@code ItemRenderer.renderStatic} drew it; {@code holder} gives the model its owner (and seed) */
	public void item(ItemStack stack, ItemDisplayContext display, @Nullable Entity holder, PoseStack poseStack, SubmitNodeCollector collector, int light) {
		this.item(stack, display, holder, poseStack, collector, light, OverlayTexture.NO_OVERLAY);
	}

	public void item(ItemStack stack, ItemDisplayContext display, @Nullable Entity holder, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
		if (!stack.isEmpty()) {
			this.resolve(stack, display, holder);
			this.submitResolved(poseStack, collector, light, overlay);
		}
	}

	/** Resolves the item's model (for {@link #resolvedIs3d()}); {@link #submitResolved} then draws it */
	public void resolve(ItemStack stack, ItemDisplayContext display, @Nullable Entity holder) {
		this.itemState.update(stack, display, holder == null ? null : holder.level(), holder instanceof LivingEntity living ? living : null, holder == null ? 0 : holder.getId() + display.ordinal());
	}

	/** Whether the resolved item is drawn as a 3D (block-lit) model, 1.21.1's {@code BakedModel.isGui3d} */
	public boolean resolvedIs3d() {
		return this.itemState.usesBlockLight();
	}

	public void submitResolved(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
		collector.submitItem(poseStack, this.itemState, light, overlay);
	}

	/** A block model as {@code BlockRenderDispatcher.renderSingleBlock} drew it (the block from 0,0,0 to 1,1,1) */
	public void block(BlockState state, PoseStack poseStack, SubmitNodeCollector collector, int light) {
		collector.submitBlock(poseStack, state, light, OverlayTexture.NO_OVERLAY);
	}
}
