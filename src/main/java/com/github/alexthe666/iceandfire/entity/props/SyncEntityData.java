package com.github.alexthe666.iceandfire.entity.props;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;


public record SyncEntityData(int entityId, CompoundTag tag) implements CustomPacketPayload {
    public static final Type<SyncEntityData> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "sync_entity_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncEntityData> STREAM_CODEC = StreamCodec.of((buf, message) -> message.encode(buf), SyncEntityData::decode);

    @Override
    public Type<SyncEntityData> type() {
        return TYPE;
    }

    public void encode(final FriendlyByteBuf buffer) {
        buffer.writeInt(entityId);
        buffer.writeNbt(tag);
    }

    public static SyncEntityData decode(final FriendlyByteBuf buffer) {
        return new SyncEntityData(buffer.readInt(), buffer.readNbt());
    }

    public static void handle(final SyncEntityData message, final IPayloadContext context) {

        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> {
                Player localPlayer = CapabilityHandler.getLocalPlayer();

                if (localPlayer != null) {
                    EntityDataProvider.getCapability(localPlayer.level().getEntity(message.entityId)).ifPresent(data -> data.deserialize(message.tag));
                }
            });
        }
    }
}
