package paulevs.edenring.registries;

import paulevs.edenring.blocks.entities.renderers.EdenChestRenderer;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;
import paulevs.edenring.platform.EdenClientPlatform;

public class EdenBlockEntitiesRenderers {
	public static void init() {
		EdenClientPlatform.blockEntityRenderer(EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
		EdenClientPlatform.blockEntityRenderer(EdenBlockEntities.CHEST, EdenChestRenderer::new);
	}
}
