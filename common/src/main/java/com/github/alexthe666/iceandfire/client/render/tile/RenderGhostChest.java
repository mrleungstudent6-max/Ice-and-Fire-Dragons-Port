package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityGhostChest;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.renderer.RenderType;
import com.mojang.math.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * The ghost chest: vanilla's chest renderer with the ghost textures of the chest atlas
 * (textures/entity/chest/ghost_chest*.png; 1.21.1 overrode the chest material). The item is vanilla's chest special model.
 */
public class RenderGhostChest implements BlockEntityRenderer<TileEntityGhostChest> {
    private static final Material SINGLE = sprite("ghost_chest");
    private static final Material LEFT = sprite("ghost_chest_left");
    private static final Material RIGHT = sprite("ghost_chest_right");
    private final ChestModel single;
    private final ChestModel left;
    private final ChestModel right;

    public RenderGhostChest(BlockEntityRendererProvider.Context context) {
        this.single = new ChestModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.CHEST));
        this.left = new ChestModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.DOUBLE_CHEST_LEFT));
        this.right = new ChestModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.DOUBLE_CHEST_RIGHT));
    }

    private static Material sprite(String name) {
        return new Material(Sheets.CHEST_SHEET, ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "entity/chest/" + name));
    }

    @Override
    public void render(@NotNull TileEntityGhostChest blockEntity, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light, int overlay, @NotNull Vec3 cameraPosition) {
        BlockState blockState = blockEntity.getBlockState();
        ChestType type = blockState.hasProperty(ChestBlock.TYPE) ? blockState.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combineResult;
        if (blockEntity.getLevel() != null && blockState.getBlock() instanceof ChestBlock chestBlock) {
            combineResult = chestBlock.combine(blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
        } else {
            combineResult = DoubleBlockCombiner.Combiner::acceptNone;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-blockState.getValue(ChestBlock.FACING).toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        float open = 1.0F - combineResult.apply(ChestBlock.opennessCombiner(blockEntity)).get(partialTicks);
        open = 1.0F - open * open * open;
        int combinedLight = combineResult.apply(new BrightnessCombiner<>()).applyAsInt(light);
        Material sprite = type == ChestType.LEFT ? LEFT : type == ChestType.RIGHT ? RIGHT : SINGLE;
        ChestModel model = type == ChestType.LEFT ? this.left : type == ChestType.RIGHT ? this.right : this.single;
        model.setupAnim(open);
        model.renderToBuffer(poseStack, sprite.buffer(buffers, RenderType::entityCutout), combinedLight, overlay);
        poseStack.popPose();
    }
}
