package paulevs.edenring.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import paulevs.edenring.ModParts;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.LevelView;
import paulevs.edenring.platform.EdenClientPlatform;
import paulevs.edenring.platform.EdenPlatform;

import java.util.List;
import java.util.function.Consumer;

/** The client side of the Eden Ring on NeoForge: what EdenRingClient asked for, given to the events */
@Mod(value = "iceandfire", dist = Dist.CLIENT)
public final class EdenRingNeoForgeClient {
	private static boolean ready;

	public EdenRingNeoForgeClient(IEventBus modBus) {
		if (!ModParts.EDEN_RING) return;
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
			prepare();
			EdenClientPlatform.LAYERS.forEach(EdenRingNeoForgeClient::setLayer);
			EdenPlatform.WOODS.forEach(Sheets::addWoodType);
		}));
		modBus.addListener((RegisterColorHandlersEvent.Block event) -> accept(EdenClientPlatform.BLOCK_COLORS, event));
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> accept(EdenClientPlatform.RENDERERS, event));
		modBus.addListener((RegisterParticleProvidersEvent event) -> accept(EdenClientPlatform.PARTICLES, event));
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			prepare();
			EdenClientPlatform.MODEL_LAYERS.forEach(event::registerLayerDefinition);
		});
		NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterEntities event) -> draw(EdenClientPlatform.BEFORE_ENTITIES, event));
		NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterParticles event) -> draw(EdenClientPlatform.AFTER_TRANSLUCENT, event));
	}

	/** With the first event that wants something: the blocks exist by then */
	private static synchronized void prepare() {
		if (ready) return;
		ready = true;
		EdenRingClient.init();
	}

	private static <E> void accept(List<Consumer<E>> registrations, E event) {
		prepare();
		registrations.forEach(registration -> registration.accept(event));
	}

	@SuppressWarnings("deprecation")
	private static void setLayer(net.minecraft.world.level.block.Block block, ChunkSectionLayer layer) {
		ItemBlockRenderTypes.setRenderLayer(block, layer);
	}

	private static void draw(List<Consumer<LevelView>> renderers, RenderLevelStageEvent event) {
		LevelView view = new LevelView(event.getCamera(), new PoseStack(), event.getFrustum(), Minecraft.getInstance().renderBuffers().bufferSource());
		renderers.forEach(renderer -> renderer.accept(view));
	}
}
