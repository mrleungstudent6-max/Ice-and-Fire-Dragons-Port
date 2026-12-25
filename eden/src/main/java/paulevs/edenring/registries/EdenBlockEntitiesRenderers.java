package paulevs.edenring.registries;

import paulevs.edenring.wood.WoodSet;
import paulevs.edenring.wood.EdenChestBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.blocks.entities.renderers.EdenChestRenderer;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

public class EdenBlockEntitiesRenderers {
	public static void init() {
		register(EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
		register(EdenBlockEntities.CHEST, EdenChestRenderer::new);
		for (WoodSet set : List.of(EdenBlocks.AURITIS_MATERIAL, EdenBlocks.BALLOON_MUSHROOM_MATERIAL, EdenBlocks.PULSE_TREE_MATERIAL, EdenBlocks.BRAIN_TREE_MATERIAL)) {
			EdenChestBlockEntity chest = new EdenChestBlockEntity(BlockPos.ZERO, set.getBlock("chest").defaultBlockState());
			BuiltinItemRendererRegistry.INSTANCE.register(set.getBlock("chest"), (stack, mode, poseStack, buffers, light, overlay) ->
				Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffers, light, overlay));
		}
	}

	private static <T extends BlockEntity> void register(BlockEntityType<T> type, BlockEntityRendererProvider<T> renderer) {
		BlockEntityRendererRegistry.register(type, renderer);
	}
}
