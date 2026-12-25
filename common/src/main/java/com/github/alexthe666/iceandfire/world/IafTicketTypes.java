package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.server.level.TicketType;

/** Chunk tickets of the mod */
public final class IafTicketTypes {
    /** Ticks a summon waits for its dragon: it may be gone from the last known position */
    public static final long SUMMON_TIMEOUT = 2_000L;

    /** Keeps the chunk of a summoned dragon loaded and ticking until it arrived; not saved, expires if the dragon never comes */
    public static final TicketType<net.minecraft.world.level.ChunkPos> SUMMONING_CRYSTAL = TicketType.create(IceAndFire.MODID + ":summoning_crystal", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), (int) SUMMON_TIMEOUT);

    private IafTicketTypes() {}
}
