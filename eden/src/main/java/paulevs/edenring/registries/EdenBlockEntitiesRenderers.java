package paulevs.edenring.registries;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.blocks.entities.renderers.EdenChestRenderer;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

public class EdenBlockEntitiesRenderers {
	public static void init() {
		register(EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
		register(EdenBlockEntities.CHEST, EdenChestRenderer::new);
	}

	private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), renderer);
	}
}
