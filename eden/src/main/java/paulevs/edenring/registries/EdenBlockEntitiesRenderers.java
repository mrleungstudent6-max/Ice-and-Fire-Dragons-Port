package paulevs.edenring.registries;

import net.minecraftforge.client.event.EntityRenderersEvent;
import paulevs.edenring.blocks.entities.renderers.EdenChestRenderer;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

public class EdenBlockEntitiesRenderers {
	public static void init(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(EdenBlockEntities.CHEST, EdenChestRenderer::new);
	}
}
