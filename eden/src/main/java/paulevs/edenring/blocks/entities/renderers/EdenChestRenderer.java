package paulevs.edenring.blocks.entities.renderers;

import paulevs.edenring.EdenRing;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.util.Mth;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import paulevs.edenring.wood.EdenChestBlockEntity;

/** The chest of the game with the textures of the wood it is made of */
public class EdenChestRenderer implements BlockEntityRenderer<EdenChestBlockEntity> {
	private final ModelPart single;
	private final ModelPart left;
	private final ModelPart right;

	public EdenChestRenderer(BlockEntityRendererProvider.Context context) {
		single = context.bakeLayer(ModelLayers.CHEST);
		left = context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT);
		right = context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT);
	}

	@Override
	public void render(EdenChestBlockEntity chest, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
		BlockState state = chest.getBlockState();
		if (!(state.getBlock() instanceof AbstractChestBlock<?> block)) return;
		DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> both = chest.getLevel() == null ? DoubleBlockCombiner.Combiner::acceptNone
			: block.combine(state, chest.getLevel(), chest.getBlockPos(), true);
		float open = 1.0F - both.apply(ChestBlock.opennessCombiner(chest)).get(partialTicks);
		open = 1.0F - open * open * open;
		boolean isLeft = state.getValue(ChestBlock.TYPE) == ChestType.LEFT;
		boolean isRight = state.getValue(ChestBlock.TYPE) == ChestType.RIGHT;
		ModelPart model = isLeft ? left : isRight ? right : single;
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(-state.getValue(ChestBlock.FACING).toYRot()));
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		model.getChild("lid").xRot = -open * Mth.HALF_PI;
		model.getChild("lock").xRot = -open * Mth.HALF_PI;
		model.render(poseStack, new Material(Sheets.CHEST_SHEET, EdenRing.makeID("entity/chest/" + Registry.BLOCK.getKey(state.getBlock()).getPath() + (isLeft ? "_left" : isRight ? "_right" : ""))).buffer(buffers, RenderType::entityCutout),
			both.apply(new BrightnessCombiner<>()).applyAsInt(light), overlay);
		poseStack.popPose();
	}
}
