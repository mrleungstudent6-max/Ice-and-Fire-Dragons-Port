package paulevs.edenring.blocks.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.wood.EdenChestBlockEntity;

/** The chest of the game with the textures of the wood it is made of */
public class EdenChestRenderer implements BlockEntityRenderer<EdenChestBlockEntity> {
	private final ChestModel single;
	private final ChestModel left;
	private final ChestModel right;

	public EdenChestRenderer(BlockEntityRendererProvider.Context context) {
		single = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
		left = new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT));
		right = new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT));
	}

	@Override
	public void render(EdenChestBlockEntity chest, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
		BlockState state = chest.getBlockState();
		if (chest.getLevel() == null || !(state.getBlock() instanceof AbstractChestBlock<?> block)) return;
		DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> both = block.combine(state, chest.getLevel(), chest.getBlockPos(), true);
		float open = 1.0F - both.apply(ChestBlock.opennessCombiner(chest)).get(partialTicks);
		open = 1.0F - open * open * open;
		boolean isLeft = state.getValue(ChestBlock.TYPE) == ChestType.LEFT;
		boolean isRight = state.getValue(ChestBlock.TYPE) == ChestType.RIGHT;
		ChestModel model = isLeft ? left : isRight ? right : single;
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(ChestBlock.FACING).toYRot()));
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		model.setupAnim(open);
		model.renderToBuffer(poseStack, new Material(Sheets.CHEST_SHEET, BuiltInRegistries.BLOCK.getKey(state.getBlock()).withPath(path -> "entity/chest/" + path + (isLeft ? "_left" : isRight ? "_right" : ""))).buffer(buffers, RenderType::entityCutout),
			both.apply(new BrightnessCombiner<>()).applyAsInt(light), overlay);
		poseStack.popPose();
	}
}
