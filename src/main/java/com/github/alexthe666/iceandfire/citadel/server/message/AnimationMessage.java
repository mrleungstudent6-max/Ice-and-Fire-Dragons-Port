package com.github.alexthe666.iceandfire.citadel.server.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.network.FriendlyByteBuf;
import com.github.alexthe666.iceandfire.forge.network.NetworkEvent;

import java.util.function.Supplier;

public class AnimationMessage {

    private int entityID;
    private int index;

    public AnimationMessage(int entityID, int index) {
        this.entityID = entityID;
        this.index = index;
    }

    public static class Handler {
        public Handler() {
        }

        public static void handle(AnimationMessage message, Supplier<NetworkEvent.Context> context) {
            // not on the network thread, where the entity of the packet before may not be there yet
            context.get().enqueueWork(() -> IceAndFire.PROXY.handleAnimationPacket(message.entityID, message.index));
            context.get().setPacketHandled(true);
        }
    }

    public static AnimationMessage read(FriendlyByteBuf buf) {
        return new AnimationMessage(buf.readInt(), buf.readInt());
    }

    public static void write(AnimationMessage message, FriendlyByteBuf buf) {
        buf.writeInt(message.entityID);
        buf.writeInt(message.index);
    }
}
