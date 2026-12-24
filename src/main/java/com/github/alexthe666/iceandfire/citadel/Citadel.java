package com.github.alexthe666.iceandfire.citadel;

import com.github.alexthe666.iceandfire.IceAndFire;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** What the relocated part of Citadel uses of its main class */
public final class Citadel {
    public static final Logger LOGGER = LogManager.getLogger("iceandfire/citadel");

    private Citadel() {
    }

    public static <MSG> void sendMSGToAll(MSG message) {
        IceAndFire.sendMSGToAll(message);
    }
}
