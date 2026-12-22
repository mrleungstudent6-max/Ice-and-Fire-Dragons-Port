package com.github.alexthe666.iceandfire.forge.common.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Chunks kept loaded for a summoning crystal. Not saved, unlike Forge's: the summons they wait for are only in memory, a
 * saved ticket would keep the chunk loaded for good after a restart.
 */
public final class ForgeChunkManager {
    private record Owner(String modid, java.util.UUID entity) {
    }

    private record Ticket(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, ChunkPos pos, Owner owner) {
    }

    private static final TicketType<Owner> TYPE = TicketType.create("iceandfire:summoning_crystal", java.util.Comparator.comparing(Owner::entity));
    private static final Set<Ticket> TICKETS = new HashSet<>();

    private ForgeChunkManager() {
    }

    /** @return whether something changed */
    public static boolean forceChunk(ServerLevel level, String modid, Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        Owner key = new Owner(modid, Objects.requireNonNull(owner).getUUID());
        Ticket ticket = new Ticket(level.dimension(), pos, key);
        if (add) {
            if (!TICKETS.add(ticket)) {
                return false;
            }
            level.getChunkSource().addRegionTicket(TYPE, pos, 2, key);
        } else {
            if (!TICKETS.remove(ticket)) {
                return false;
            }
            level.getChunkSource().removeRegionTicket(TYPE, pos, 2, key);
        }
        return true;
    }

    public static void clear() {
        TICKETS.clear();
    }
}
