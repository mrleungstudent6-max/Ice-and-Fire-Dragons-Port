package paulevs.edenring.registries;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.blocks.entities.renderers.EdenChestRenderer;
import paulevs.edenring.platform.EdenClientPlatform;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

public class EdenBlockEntitiesRenderers {
	public static void init() {
		register(EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
		register(EdenBlockEntities.CHEST, EdenChestRenderer::new);
	}

	private static <T extends BlockEntity> void register(BlockEntityType<T> type, BlockEntityRendererProvider<T> renderer) {
		EdenClientPlatform.blockEntityRenderer(type, renderer);
	}
}
