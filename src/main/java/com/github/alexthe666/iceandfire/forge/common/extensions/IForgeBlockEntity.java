package com.github.alexthe666.iceandfire.forge.common.extensions;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

/** A block entity that reads its update packet itself */
public interface IForgeBlockEntity {
    void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet);
}
