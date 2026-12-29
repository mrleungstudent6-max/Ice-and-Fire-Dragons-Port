package paulevs.edenring.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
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
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
			prepare();
			EdenClientPlatform.LAYERS.forEach(EdenRingNeoForgeClient::setLayer);
			EdenPlatform.WOODS.forEach(Sheets::addWoodType);
		}));
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
			prepare();
			EdenClientPlatform.RENDERERS.forEach(renderer -> renderer.accept(event));
		});
		modBus.addListener((RegisterParticleProvidersEvent event) -> {
			prepare();
			EdenClientPlatform.PARTICLES.forEach(particle -> particle.accept(event));
		});
		modBus.addListener((RegisterColorHandlersEvent.Block event) -> {
			prepare();
			EdenClientPlatform.BLOCK_COLORS.forEach(color -> color.accept(event));
		});
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			prepare();
			EdenClientPlatform.MODEL_LAYERS.forEach(event::registerLayerDefinition);
		});
		NeoForge.EVENT_BUS.addListener((ExtractLevelRenderStateEvent event) -> EdenClientPlatform.FRUSTUM.forEach(user -> user.accept(event.getFrustum())));
		// the queue of the entities, which are drawn right after this
		NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterOpaqueBlocks event) -> {
			LevelSubmits submits = new LevelSubmits(event.getLevelRenderState(), Minecraft.getInstance().gameRenderer.getSubmitNodeStorage(), new PoseStack());
			EdenClientPlatform.LEVEL_SUBMITS.forEach(renderer -> renderer.accept(submits));
		});
	}

	@SuppressWarnings("deprecation")
	private static void setLayer(Block block, ChunkSectionLayer layer) {
		ItemBlockRenderTypes.setRenderLayer(block, layer);
	}

	/** With the first event that wants something: the blocks exist by then */
	private static synchronized void prepare() {
		if (ready) return;
		ready = true;
		EdenRingClient.init();
	}
}
