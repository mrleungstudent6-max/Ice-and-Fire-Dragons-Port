package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.forge.network.NetworkEvent;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class MessageHandler {

    public MessageHandler() {
    }

    public static <MSG> BiConsumer<MSG , Supplier<NetworkEvent.Context>> handle(BiConsumer<MSG, Supplier<NetworkEvent.Context>> messageConsumer) {
        return (msg, ctx) -> {
            ctx.get().enqueueWork(() -> messageConsumer.accept(msg, ctx));
            ctx.get().setPacketHandled(true);
        };
    }
}
