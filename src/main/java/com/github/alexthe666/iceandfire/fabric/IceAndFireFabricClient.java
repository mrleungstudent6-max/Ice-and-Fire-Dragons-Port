package com.github.alexthe666.iceandfire.fabric;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.IafClientSetup;
import com.github.alexthe666.iceandfire.event.ClientEvents;
import com.github.alexthe666.iceandfire.forge.client.event.RenderLevelStageEvent;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.minecraft.client.renderer.Sheets;

/** The client side of the mod on Fabric: what the Forge mod did in FMLClientSetupEvent and the client's registry events */
public final class IceAndFireFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (!paulevs.edenring.ModParts.ICE_AND_FIRE) {
            return; // content = "eden_ring"
        }
        var channel = IceAndFire.NETWORK_WRAPPER;
        channel.toServer = buf -> ClientPlayNetworking.send(channel.name(), buf);
        ClientPlayNetworking.registerGlobalReceiver(channel.name(), (client, handler, buf, sender) -> channel.receiveOnClient(buf, client));

        IafClientSetup.setupShaders();
        IafClientSetup.setupClient();
        IceAndFire.PROXY.clientInit();
        ClientItems.register();
        ClientSpriteRegistryCallback.event(Sheets.CHEST_SHEET).register((atlas, registry) -> {
            registry.register(IafClientSetup.GHOST_CHEST_LOCATION);
            registry.register(IafClientSetup.GHOST_CHEST_LEFT_LOCATION);
            registry.register(IafClientSetup.GHOST_CHEST_RIGHT_LOCATION);
        });

        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        WorldRenderEvents.BEFORE_ENTITIES.register(context -> post(RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS, context));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> post(RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS, context));
    }

    private static void post(RenderLevelStageEvent.Stage stage, WorldRenderContext context) {
        MinecraftForge.EVENT_BUS.post(new RenderLevelStageEvent(stage, context.matrixStack(), context.tickDelta(), context.camera()));
    }
}
