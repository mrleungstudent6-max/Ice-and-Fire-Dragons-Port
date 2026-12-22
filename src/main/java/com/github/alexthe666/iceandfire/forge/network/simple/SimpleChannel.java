package com.github.alexthe666.iceandfire.forge.network.simple;

import com.github.alexthe666.iceandfire.forge.network.NetworkDirection;
import com.github.alexthe666.iceandfire.forge.network.NetworkEvent;
import com.github.alexthe666.iceandfire.forge.network.PacketDistributor;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.thread.BlockableEventLoop;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Forge's numbered messages on one Fabric channel: the number, then what the message wrote. */
public final class SimpleChannel {
    private record Type<T>(int id, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder,
                           BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
    }

    private final ResourceLocation name;
    private final Map<Class<?>, Type<?>> byClass = new HashMap<>();
    private final Map<Integer, Type<?>> byId = new HashMap<>();
    /** Set by the client's initializer: sends to the server */
    public Consumer<FriendlyByteBuf> toServer = buf -> {
        throw new IllegalStateException("Not a client");
    };

    public SimpleChannel(ResourceLocation name) {
        this.name = name;
        ServerPlayNetworking.registerGlobalReceiver(name, (server, player, handler, buf, sender) ->
                this.receive(buf, new NetworkEvent.Context(NetworkDirection.PLAY_TO_SERVER, server, player)));
    }

    public ResourceLocation name() {
        return this.name;
    }

    public <T> void registerMessage(int id, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder,
                                    BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        Type<T> message = new Type<>(id, encoder, decoder, handler);
        this.byClass.put(type, message);
        this.byId.put(id, message);
    }

    @SuppressWarnings("unchecked")
    private <T> FriendlyByteBuf encode(T message) {
        Type<T> type = (Type<T>) this.byClass.get(message.getClass());
        if (type == null) {
            throw new IllegalArgumentException("Not a message of " + this.name + ": " + message.getClass());
        }
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(type.id());
        type.encoder().accept(message, buf);
        return buf;
    }

    /** On the network thread, as on Forge; the handlers enqueue what touches the game */
    public void receive(FriendlyByteBuf buf, NetworkEvent.Context context) {
        Type<?> type = this.byId.get((int) buf.readUnsignedByte());
        if (type != null) {
            this.handle(type, buf, context);
        }
    }

    private <T> void handle(Type<T> type, FriendlyByteBuf buf, NetworkEvent.Context context) {
        type.handler().accept(type.decoder().apply(buf), () -> context);
    }

    public void receiveOnClient(FriendlyByteBuf buf, BlockableEventLoop<?> client) {
        this.receive(buf, new NetworkEvent.Context(NetworkDirection.PLAY_TO_CLIENT, client, null));
    }

    public <T> void sendToServer(T message) {
        this.toServer.accept(this.encode(message));
    }

    public <T> void sendTo(T message, ServerPlayer player) {
        ServerPlayNetworking.send(player, this.name, this.encode(message));
    }

    public <T> void send(PacketDistributor.PacketTarget target, T message) {
        for (ServerPlayer player : target.players().get()) {
            this.sendTo(message, player);
        }
    }
}
