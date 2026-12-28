package paulevs.edenring.neoforge;

import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;
import paulevs.edenring.ModParts;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.LevelSubmits;
import paulevs.edenring.platform.EdenClientPlatform;

import java.util.List;

/** The client side of the Eden Ring on NeoForge: what EdenRingClient asked for, given to the events */
@Mod(value = "iceandfire", dist = Dist.CLIENT)
public final class EdenRingNeoForgeClient {
	private static boolean ready;

	public EdenRingNeoForgeClient(IEventBus modBus) {
		if (!ModParts.EDEN_RING) return;
		// renderers and particles are entries of the client registries
		modBus.addListener((RegisterEvent event) -> {
			if (event.getRegistryKey() == ClientRegistries.ENTITY_RENDERER) run(EdenClientPlatform.ENTITY_RENDERERS);
			else if (event.getRegistryKey() == ClientRegistries.BLOCK_ENTITY_RENDERER) run(EdenClientPlatform.BLOCK_ENTITY_RENDERERS);
			else if (event.getRegistryKey() == ClientRegistries.PARTICLE_PROVIDER) run(EdenClientPlatform.PARTICLES);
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

	private static void run(List<Runnable> registrations) {
		prepare();
		registrations.forEach(Runnable::run);
	}
}
