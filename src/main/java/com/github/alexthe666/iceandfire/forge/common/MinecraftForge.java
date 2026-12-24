package com.github.alexthe666.iceandfire.forge.common;

import com.github.alexthe666.iceandfire.forge.eventbus.api.IEventBus;

public final class MinecraftForge {
    public static final IEventBus EVENT_BUS = new IEventBus();

    private MinecraftForge() {
    }
}
