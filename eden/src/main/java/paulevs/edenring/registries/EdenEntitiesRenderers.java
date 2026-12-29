package paulevs.edenring.registries;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.client.entities.renderers.DiskwingEntityRenderer;
import paulevs.edenring.client.entities.renderers.EdenPaintingRenderer;
import paulevs.edenring.client.entities.renderers.LightningRayRenderer;
import paulevs.edenring.platform.EdenClientPlatform;

public class EdenEntitiesRenderers {
	public static final ModelLayerLocation DISKWING_MODEL = new ModelLayerLocation(EdenRing.makeID("diskwing"), "main");

	public static void init() {
		register(EdenEntities.LIGHTNING_RAY, LightningRayRenderer::new);
		register(EdenEntities.LIMPHIUM_PAINTING, EdenPaintingRenderer::new);
		register(EdenEntities.DISKWING, DiskwingEntityRenderer::new);
		register(EdenEntities.CHAIR, NoopRenderer::new);
		EdenClientPlatform.modelLayer(DISKWING_MODEL, DiskwingEntityModel::getTexturedModelData);
	}

	private static <T extends Entity> void register(EntityType<T> type, EntityRendererProvider<T> renderer) {
		EdenClientPlatform.entityRenderer(type, renderer);
	}
}
