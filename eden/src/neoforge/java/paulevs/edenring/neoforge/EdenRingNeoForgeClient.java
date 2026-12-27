package paulevs.edenring.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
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
		modBus.addListener((RegisterColorHandlersEvent.Item event) -> accept(EdenClientPlatform.ITEM_COLORS, event));
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> accept(EdenClientPlatform.RENDERERS, event));
		modBus.addListener((RegisterParticleProvidersEvent event) -> accept(EdenClientPlatform.PARTICLES, event));
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			prepare();
			EdenClientPlatform.MODEL_LAYERS.forEach(event::registerLayerDefinition);
		});
		modBus.addListener((RegisterClientExtensionsEvent event) -> {
			prepare();
			EdenClientPlatform.ITEM_RENDERERS.forEach((item, draw) -> event.registerItem(new ItemRenderer(draw), item));
		});
		modBus.addListener((RegisterDimensionSpecialEffectsEvent event) -> {
			prepare();
			// the dimension type of the mod names them (see neoforge/build.gradle)
			EdenClientPlatform.SKIES.forEach((dimension, sky) -> event.register(dimension.location(), new Sky(sky)));
		});
		NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
			if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) draw(EdenClientPlatform.BEFORE_ENTITIES, event);
			else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) draw(EdenClientPlatform.AFTER_TRANSLUCENT, event);
		});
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
	private static void setLayer(net.minecraft.world.level.block.Block block, net.minecraft.client.renderer.RenderType layer) {
		ItemBlockRenderTypes.setRenderLayer(block, layer);
	}

	private static void draw(List<Consumer<LevelView>> renderers, RenderLevelStageEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		LevelView view = new LevelView(minecraft.level, event.getCamera(), event.getPoseStack(), event.getModelViewMatrix(), event.getProjectionMatrix(),
			event.getPartialTick().getGameTimeDeltaPartialTick(false), event.getFrustum(), minecraft.renderBuffers().bufferSource());
		renderers.forEach(renderer -> renderer.accept(view));
	}

	private static final class ItemRenderer implements IClientItemExtensions {
		private final EdenClientPlatform.ItemDraw draw;
		private BlockEntityWithoutLevelRenderer renderer;

		private ItemRenderer(EdenClientPlatform.ItemDraw draw) {
			this.draw = draw;
		}

		@Override
		public BlockEntityWithoutLevelRenderer getCustomRenderer() {
			if (renderer == null) {
				Minecraft minecraft = Minecraft.getInstance();
				renderer = new BlockEntityWithoutLevelRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels()) {
					@Override
					public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
						draw.render(poseStack, buffers, light, overlay);
					}
				};
			}
			return renderer;
		}
	}

	/** The fog of the overworld, as in the original, with another sky and no clouds of the game */
	private static final class Sky extends DimensionSpecialEffects.OverworldEffects {
		private final Consumer<LevelView> sky;

		private Sky(Consumer<LevelView> sky) {
			this.sky = sky;
		}

		@Override
		public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelView, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
			sky.accept(new LevelView(level, camera, new PoseStack(), modelView, projection, partialTick, Minecraft.getInstance().levelRenderer.getFrustum(), Minecraft.getInstance().renderBuffers().bufferSource()));
			return true;
		}

		@Override
		public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, double x, double y, double z, Matrix4f modelView, Matrix4f projection) {
			return true;
		}
	}
}
