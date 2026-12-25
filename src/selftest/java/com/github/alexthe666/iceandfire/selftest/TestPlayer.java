package com.github.alexthe666.iceandfire.selftest;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A real server player without a client: all of the game's own code runs, the packets to the client are counted only. */
final class TestPlayer extends ServerPlayer {
    final List<Packet<?>> sent = new ArrayList<>();

    TestPlayer(ServerLevel level, String name) {
        super(level.getServer(), level, new GameProfile(UUID.randomUUID(), name), net.minecraft.server.level.ClientInformation.createDefault());
        this.connection = new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND) {
            @Override
            public void setListener(net.minecraft.network.PacketListener listener) {
                // there is no channel to set the protocol of
            }
        }, this, net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile())) {
            @Override
            public void send(Packet<?> packet) {
                sent.add(packet);
            }

            @Override
            public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
                sent.add(packet);
            }

            @Override
            public void teleport(double x, double y, double z, float yaw, float pitch) {
                player.absMoveTo(x, y, z, yaw, pitch);
            }
        };
        for (int i = 0; i < 61; i++) {
            this.tick(); // the 60 ticks without damage after joining
        }
    }

    void hold(ItemStack stack) {
        this.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        this.attackStrengthTicker = 100;
    }

    /** Taken out of the level before: usable again */
    void back() {
        this.unsetRemoved();
    }

    /** A full hit: no cooldown of the last one */
    void hit(Entity target) {
        this.attackStrengthTicker = 100;
        target.invulnerableTime = 0;
        this.attack(target);
    }

    static float damage(LivingEntity target, DamageSource source, float amount) {
        target.invulnerableTime = 0;
        target.setHealth(target.getMaxHealth());
        target.hurt(source, amount);
        return target.getMaxHealth() - target.getHealth();
    }
}
