package com.github.alexthe666.iceandfire.forge.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public final class PacketDistributor<T> {
    public static final PacketDistributor<Entity> TRACKING_ENTITY = new PacketDistributor<>(PlayerLookup::tracking);
    public static final PacketDistributor<Entity> TRACKING_ENTITY_AND_SELF = new PacketDistributor<>(entity -> {
        Set<ServerPlayer> players = new LinkedHashSet<>(PlayerLookup.tracking(entity));
        if (entity instanceof ServerPlayer player) {
            players.add(player);
        }
        return players;
    });
    public static final PacketDistributor<ServerPlayer> PLAYER = new PacketDistributor<>(List::of);

    private final Function<T, Collection<ServerPlayer>> players;

    private PacketDistributor(Function<T, Collection<ServerPlayer>> players) {
        this.players = players;
    }

    public PacketTarget with(Supplier<? extends T> target) {
        return new PacketTarget(() -> this.players.apply(target.get()));
    }

    public record PacketTarget(Supplier<Collection<ServerPlayer>> players) {
    }
}
