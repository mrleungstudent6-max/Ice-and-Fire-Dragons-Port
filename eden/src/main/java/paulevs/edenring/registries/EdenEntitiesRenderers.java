package paulevs.edenring.registries;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.client.entities.renderers.DiskwingEntityRenderer;
import paulevs.edenring.client.entities.renderers.EdenPaintingRenderer;
import paulevs.edenring.client.entities.renderers.LightningRayRenderer;

public class EdenEntitiesRenderers {
	public static final ModelLayerLocation DISKWING_MODEL = new ModelLayerLocation(EdenRing.makeID("diskwing"), "main");

	public static void init() {
		register(EdenEntities.LIGHTNING_RAY, LightningRayRenderer::new);
		register(EdenEntities.LIMPHIUM_PAINTING, EdenPaintingRenderer::new);
		register(EdenEntities.DISKWING, DiskwingEntityRenderer::new);
		register(EdenEntities.CHAIR, NoopRenderer::new);
		ModelLayerRegistry.registerModelLayer(DISKWING_MODEL, DiskwingEntityModel::getTexturedModelData);
	}

	private static <T extends Entity> void register(EntityType<T> type, EntityRendererProvider<T> renderer) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer);
	}
}
