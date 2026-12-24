package com.github.alexthe666.iceandfire.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the mod uses of 1.21.9's {@code SubmitNodeCollector}, on 1.21.8: the game still draws at once into a
 * {@link MultiBufferSource}, so every call draws here and now, in the order of the calls. The renderers and layers
 * stay the same as in the 1.21.11 and 26.x versions of the mod.
 */
public record SubmitNodeCollector(MultiBufferSource buffers) {
    /** Geometry drawn by hand with the pose of the call */
    @FunctionalInterface
    public interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer consumer);
    }

    public void submitCustomGeometry(PoseStack poseStack, RenderType type, CustomGeometryRenderer renderer) {
        renderer.render(poseStack.last(), this.buffers.getBuffer(type));
    }

    /** A block as {@code BlockRenderDispatcher.renderSingleBlock} draws it (the block from 0,0,0 to 1,1,1) */
    public void submitBlock(PoseStack poseStack, BlockState state, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, this.buffers, light, overlay);
    }

    /** A resolved item */
    public void submitItem(PoseStack poseStack, ItemStackRenderState item, int light, int overlay) {
        item.render(poseStack, this.buffers, light, overlay);
    }
}
