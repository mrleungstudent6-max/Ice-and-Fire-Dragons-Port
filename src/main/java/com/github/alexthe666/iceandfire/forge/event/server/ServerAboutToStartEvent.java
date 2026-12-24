package com.github.alexthe666.iceandfire.forge.event.server;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import net.minecraft.server.MinecraftServer;

public class ServerAboutToStartEvent extends Event {
    private final MinecraftServer server;

    public ServerAboutToStartEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}
