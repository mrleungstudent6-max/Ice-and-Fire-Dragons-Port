package paulevs.edenring.wood;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Drawn like the chest itself */
public class EdenChestItem extends BlockItem {
	public EdenChestItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new IClientItemExtensions() {
			private BlockEntityWithoutLevelRenderer renderer;

			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				if (renderer == null) {
					Minecraft minecraft = Minecraft.getInstance();
					EdenChestBlockEntity chest = new EdenChestBlockEntity(BlockPos.ZERO, getBlock().defaultBlockState());
					renderer = new BlockEntityWithoutLevelRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels()) {
						@Override
						public void renderByItem(ItemStack stack, ItemTransforms.TransformType mode, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
							Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffers, light, overlay);
						}
					};
				}
				return renderer;
			}
		});
	}
}
