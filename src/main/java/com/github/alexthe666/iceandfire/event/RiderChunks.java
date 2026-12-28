package com.github.alexthe666.iceandfire.event;

import com.github.alexthe666.iceandfire.entity.util.ICustomMoveController;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * A flying mount can outrun the ticking chunks of a slow server. Then the mount is no longer ticked, and only its tick moves
 * the rider along: the server loads chunks around the rider's old place for ever, and the rider cannot get off.
 */
public final class RiderChunks {
    private RiderChunks() {
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Entity mount = player.getVehicle();
            if (mount instanceof ICustomMoveController && player.level() instanceof ServerLevel level && !level.isPositionEntityTicking(mount.blockPosition())) {
                if (player.isShiftKeyDown()) {
                    player.stopRiding();
                    player.setShiftKeyDown(false);
                } else {
                    mount.positionRider(player);
                }
                level.getChunkSource().move(player);
            }
        }
    }
}
