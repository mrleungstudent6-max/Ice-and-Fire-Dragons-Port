package paulevs.edenring.registries;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.entity.NoopRenderer;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.client.entities.renderers.DiskwingEntityRenderer;
import paulevs.edenring.client.entities.renderers.EdenPaintingRenderer;
import paulevs.edenring.client.entities.renderers.LightningRayRenderer;

public class EdenEntitiesRenderers {
	public static final ModelLayerLocation DISKWING_MODEL = new ModelLayerLocation(EdenRing.makeID("diskwing"), "main");

	public static void init(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(EdenEntities.LIGHTNING_RAY, LightningRayRenderer::new);
		event.registerEntityRenderer(EdenEntities.LIMPHIUM_PAINTING, EdenPaintingRenderer::new);
		event.registerEntityRenderer(EdenEntities.DISKWING, DiskwingEntityRenderer::new);
		event.registerEntityRenderer(EdenEntities.CHAIR, NoopRenderer::new);
	}

	public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(DISKWING_MODEL, DiskwingEntityModel::getTexturedModelData);
	}
}
