package com.github.alexthe666.iceandfire.forge.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.thread.BlockableEventLoop;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public final class NetworkEvent {
    private NetworkEvent() {
    }

    /** Where a message came from; {@link #enqueueWork} runs on the thread of the game. */
    public static final class Context {
        private final NetworkDirection direction;
        private final BlockableEventLoop<?> executor;
        private final ServerPlayer sender;
        private boolean handled;

        public Context(NetworkDirection direction, BlockableEventLoop<?> executor, @Nullable ServerPlayer sender) {
            this.direction = direction;
            this.executor = executor;
            this.sender = sender;
        }

        public NetworkDirection getDirection() {
            return this.direction;
        }

        public @Nullable ServerPlayer getSender() {
            return this.sender;
        }

        public CompletableFuture<Void> enqueueWork(Runnable work) {
            return this.executor.submit(work);
        }

        public void setPacketHandled(boolean handled) {
            this.handled = handled;
        }

        public boolean getPacketHandled() {
            return this.handled;
        }
    }
}
