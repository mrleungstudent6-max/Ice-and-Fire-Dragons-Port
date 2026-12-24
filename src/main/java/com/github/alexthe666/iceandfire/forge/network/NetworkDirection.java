package com.github.alexthe666.iceandfire.forge.network;

import com.github.alexthe666.iceandfire.forge.fml.LogicalSide;

public enum NetworkDirection {
    PLAY_TO_SERVER(LogicalSide.SERVER), PLAY_TO_CLIENT(LogicalSide.CLIENT);

    private final LogicalSide receptionSide;

    NetworkDirection(LogicalSide receptionSide) {
        this.receptionSide = receptionSide;
    }

    public LogicalSide getReceptionSide() {
        return this.receptionSide;
    }
}
