package paulevs.edenring.neoforge;

import net.minecraft.client.renderer.Sheets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.common.NeoForge;
import paulevs.edenring.ModParts;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.LevelSubmits;
import paulevs.edenring.platform.EdenClientPlatform;
import paulevs.edenring.platform.EdenPlatform;

/** The client side of the Eden Ring on NeoForge: what EdenRingClient asked for, given to the events */
@Mod(value = "iceandfire", dist = Dist.CLIENT)
public final class EdenRingNeoForgeClient {
	private static boolean ready;

	public EdenRingNeoForgeClient(IEventBus modBus) {
		if (!ModParts.EDEN_RING) return;
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> EdenPlatform.WOODS.forEach(Sheets::addWoodType)));
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
			prepare();
			EdenClientPlatform.RENDERERS.forEach(renderer -> renderer.accept(event));
		});
		modBus.addListener((RegisterParticleProvidersEvent event) -> {
			prepare();
			EdenClientPlatform.PARTICLES.forEach(particle -> particle.accept(event));
		});
		modBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> {
			prepare();
			EdenClientPlatform.BLOCK_TINTS.forEach(tint -> tint.accept(event));
		});
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			prepare();
			EdenClientPlatform.MODEL_LAYERS.forEach(event::registerLayerDefinition);
		});
		NeoForge.EVENT_BUS.addListener((SubmitCustomGeometryEvent event) -> {
			LevelSubmits submits = new LevelSubmits(event.getLevelRenderState(), event.getSubmitNodeCollector(), event.getPoseStack());
			EdenClientPlatform.LEVEL_SUBMITS.forEach(renderer -> renderer.accept(submits));
		});
	}

	/** With the first event that wants something: the blocks exist by then */
	private static synchronized void prepare() {
		if (ready) return;
		ready = true;
		EdenRingClient.init();
	}
}
