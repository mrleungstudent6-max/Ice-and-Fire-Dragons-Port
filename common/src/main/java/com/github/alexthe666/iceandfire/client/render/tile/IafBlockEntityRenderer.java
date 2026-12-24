package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.client.render.IafBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/** The mod's block entity renderers: {@link #renderLegacy} (1.21.1's render) draws into an {@link IafBufferSource} */
public abstract class IafBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    @Override
    public void render(@NotNull T blockEntity, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource target, int light, int overlay, @NotNull Vec3 cameraPosition) {
        IafBufferSource buffers = new IafBufferSource();
        this.renderLegacy(blockEntity, partialTicks, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        buffers.submit(target);
    }

    /** 1.21.1's {@code render(blockEntity, partialTicks, poseStack, buffers, light, overlay)} */
    protected abstract void renderLegacy(T blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay);
}
