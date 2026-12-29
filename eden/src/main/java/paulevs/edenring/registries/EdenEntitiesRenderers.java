package paulevs.edenring.registries;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.NoopRenderer;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.client.entities.renderers.DiskwingEntityRenderer;
import paulevs.edenring.client.entities.renderers.EdenPaintingRenderer;
import paulevs.edenring.client.entities.renderers.LightningRayRenderer;
import paulevs.edenring.platform.EdenClientPlatform;

public class EdenEntitiesRenderers {
	public static final ModelLayerLocation DISKWING_MODEL = new ModelLayerLocation(EdenRing.makeID("diskwing"), "main");

	public static void init() {
		EdenClientPlatform.entityRenderer(EdenEntities.LIGHTNING_RAY, LightningRayRenderer::new);
		EdenClientPlatform.entityRenderer(EdenEntities.LIMPHIUM_PAINTING, EdenPaintingRenderer::new);
		EdenClientPlatform.entityRenderer(EdenEntities.DISKWING, DiskwingEntityRenderer::new);
		EdenClientPlatform.entityRenderer(EdenEntities.CHAIR, NoopRenderer::new);
		EdenClientPlatform.modelLayer(DISKWING_MODEL, DiskwingEntityModel::getTexturedModelData);
	}
}
