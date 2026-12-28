package com.github.alexthe666.iceandfire.selftest;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;

import java.util.function.Consumer;

/** Starts the tests, which are in runs from the source only, and gives them the events of Forge */
@Mod.EventBusSubscriber(modid = "iceandfire", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeTests {
    private ForgeTests() {
    }

    @SubscribeEvent
    public static void start(FMLConstructModEvent event) {
        event.enqueueWork(SelfTest::init);
    }

    static void serverTick(Consumer<MinecraftServer> test) {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                test.accept(net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer());
            }
        });
    }

    static void clientTick(Runnable test) {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                test.run();
            }
        });
    }

    static void join(Consumer<ServerPlayer> test) {
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> test.accept((ServerPlayer) event.getEntity()));
    }

    static void leave(Consumer<ServerPlayer> test) {
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> test.accept((ServerPlayer) event.getEntity()));
    }
}
