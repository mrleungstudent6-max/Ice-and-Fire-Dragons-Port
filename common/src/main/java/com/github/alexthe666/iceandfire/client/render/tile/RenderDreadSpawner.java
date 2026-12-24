package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.entity.tile.TileEntityDreadSpawner;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.SpawnerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/** The spinning mob in the dread spawner: vanilla's spawner renderer on the dread spawner's BaseSpawner */
public class RenderDreadSpawner<T extends TileEntityDreadSpawner> implements BlockEntityRenderer<T> {
    private final EntityRenderDispatcher entityRenderer;

    public RenderDreadSpawner(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.getEntityRenderer();
    }

    @Override
    public void render(@NotNull T blockEntity, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light, int overlay, @NotNull Vec3 cameraPosition) {
        if (blockEntity.getLevel() == null) {
            return;
        }
        BaseSpawner spawner = blockEntity.getSpawner();
        Entity displayEntity = spawner.getOrCreateDisplayEntity(blockEntity.getLevel(), blockEntity.getBlockPos());
        if (displayEntity != null) {
            SpawnerRenderer.renderEntityInSpawner(partialTicks, poseStack, buffers, light, displayEntity, this.entityRenderer, spawner.getoSpin(), spawner.getSpin());
        }
    }
}
