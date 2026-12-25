package com.github.alexthe666.iceandfire.fabric;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/** Whether changes of the config files count already, see ForgeConfigWatcherMixin */
public final class ConfigStart {
    public static volatile boolean done;

    private ConfigStart() {}

    /** A world or a server starts: the configs were written long before */
    static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> done = true);
    }
}
