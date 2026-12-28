package paulevs.edenring.forge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.Sheets;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRenderLayers;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.LevelView;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;
import paulevs.edenring.client.environment.renderers.EdenSprites;
import paulevs.edenring.registries.EdenBlockEntitiesRenderers;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntitiesRenderers;
import paulevs.edenring.registries.EdenParticleFactories;

import java.util.List;

/** The client side of the Eden Ring on Forge */
final class EdenRingForgeClient {
	private EdenRingForgeClient() {}

	static void init(IEventBus modBus) {
		EdenRingClient.init();
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
			EdenRenderLayers.init();
			for (var wood : List.of(EdenBlocks.AURITIS_MATERIAL, EdenBlocks.BALLOON_MUSHROOM_MATERIAL, EdenBlocks.PULSE_TREE_MATERIAL, EdenBlocks.BRAIN_TREE_MATERIAL)) Sheets.addWoodType(wood.type);
		}));
		modBus.addListener((RegisterColorHandlersEvent.Block event) -> EdenRingClient.blockColors(event));
		modBus.addListener((RegisterColorHandlersEvent.Item event) -> EdenRingClient.itemColors(event));
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
			EdenBlockEntitiesRenderers.init(event);
			EdenEntitiesRenderers.init(event);
		});
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> EdenEntitiesRenderers.layers(event));
		modBus.addListener((RegisterParticleProvidersEvent event) -> EdenParticleFactories.register(event));
		modBus.addListener((TextureStitchEvent.Pre event) -> {
			if (!event.getAtlas().location().equals(Sheets.CHEST_SHEET)) return;
			for (String wood : new String[] {"auritis", "balloon_mushroom", "brain_tree", "pulse_tree"}) {
				for (String side : new String[] {"", "_left", "_right"}) event.addSprite(EdenRing.makeID("entity/chest/" + wood + "_chest" + side));
			}
		});
		// the dimension type of the mod names it (data/edenring/dimension_type/edenring.json)
		modBus.addListener((RegisterDimensionSpecialEffectsEvent event) -> event.register(EdenRing.EDEN_RING_KEY.location(), new Sky()));
		MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
			if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) EdenRingClient.submitBalloonOutline(view(event));
			else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) EdenSprites.submit(view(event));
		});
	}

	private static LevelView view(RenderLevelStageEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		return new LevelView(minecraft.level, event.getCamera(), event.getPoseStack(), event.getProjectionMatrix(), event.getPartialTick(), event.getFrustum(),
			minecraft.renderBuffers().bufferSource(), Minecraft.useShaderTransparency());
	}

	/** The fog of the overworld, as in the original, with another sky and no clouds of the game */
	private static final class Sky extends DimensionSpecialEffects.OverworldEffects {
		@Override
		public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
			EdenSkyRenderer.render(new LevelView(level, camera, poseStack, projection, partialTick, null, Minecraft.getInstance().renderBuffers().bufferSource(), Minecraft.useShaderTransparency()));
			return true;
		}

		/** The islands are above the clouds of the game */
		@Override
		public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, double x, double y, double z, Matrix4f projection) {
			return true;
		}
	}
}
