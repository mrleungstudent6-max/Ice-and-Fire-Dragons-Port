package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.entity.props.SyncEntityData;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class MessageHandler {
    private static final String PROTOCOL_VERSION = "1";

    private MessageHandler() {
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playBidirectional(MessageDaytime.TYPE, MessageDaytime.STREAM_CODEC, MessageDaytime.Handler::handle);
        registrar.playBidirectional(MessageDeathWormHitbox.TYPE, MessageDeathWormHitbox.STREAM_CODEC, MessageDeathWormHitbox.Handler::handle);
        registrar.playBidirectional(MessageDragonControl.TYPE, MessageDragonControl.STREAM_CODEC, MessageDragonControl.Handler::handle);
        registrar.playBidirectional(MessageDragonSetBurnBlock.TYPE, MessageDragonSetBurnBlock.STREAM_CODEC, MessageDragonSetBurnBlock.Handler::handle);
        registrar.playBidirectional(MessageDragonSyncFire.TYPE, MessageDragonSyncFire.STREAM_CODEC, MessageDragonSyncFire.Handler::handle);
        registrar.playBidirectional(MessageGetMyrmexHive.TYPE, MessageGetMyrmexHive.STREAM_CODEC, MessageGetMyrmexHive.Handler::handle);
        registrar.playBidirectional(MessageMyrmexSettings.TYPE, MessageMyrmexSettings.STREAM_CODEC, MessageMyrmexSettings.Handler::handle);
        registrar.playBidirectional(MessageHippogryphArmor.TYPE, MessageHippogryphArmor.STREAM_CODEC, MessageHippogryphArmor.Handler::handle);
        registrar.playBidirectional(MessageMultipartInteract.TYPE, MessageMultipartInteract.STREAM_CODEC, MessageMultipartInteract.Handler::handle);
        registrar.playBidirectional(MessagePlayerHitMultipart.TYPE, MessagePlayerHitMultipart.STREAM_CODEC, MessagePlayerHitMultipart.Handler::handle);
        registrar.playBidirectional(MessageSetMyrmexHiveNull.TYPE, MessageSetMyrmexHiveNull.STREAM_CODEC, MessageSetMyrmexHiveNull.Handler::handle);
        registrar.playBidirectional(MessageSirenSong.TYPE, MessageSirenSong.STREAM_CODEC, MessageSirenSong.Handler::handle);
        registrar.playBidirectional(MessageSpawnParticleAt.TYPE, MessageSpawnParticleAt.STREAM_CODEC, MessageSpawnParticleAt.Handler::handle);
        registrar.playBidirectional(MessageStartRidingMob.TYPE, MessageStartRidingMob.STREAM_CODEC, MessageStartRidingMob.Handler::handle);
        registrar.playBidirectional(MessageUpdatePixieHouse.TYPE, MessageUpdatePixieHouse.STREAM_CODEC, MessageUpdatePixieHouse.Handler::handle);
        registrar.playBidirectional(MessageUpdatePixieHouseModel.TYPE, MessageUpdatePixieHouseModel.STREAM_CODEC, MessageUpdatePixieHouseModel.Handler::handle);
        registrar.playBidirectional(MessageUpdatePixieJar.TYPE, MessageUpdatePixieJar.STREAM_CODEC, MessageUpdatePixieJar.Handler::handle);
        registrar.playBidirectional(MessageUpdatePodium.TYPE, MessageUpdatePodium.STREAM_CODEC, MessageUpdatePodium.Handler::handle);
        registrar.playBidirectional(MessageUpdateDragonforge.TYPE, MessageUpdateDragonforge.STREAM_CODEC, MessageUpdateDragonforge.Handler::handle);
        registrar.playBidirectional(MessageUpdateLectern.TYPE, MessageUpdateLectern.STREAM_CODEC, MessageUpdateLectern.Handler::handle);
        registrar.playBidirectional(MessageSyncPath.TYPE, MessageSyncPath.STREAM_CODEC, MessageSyncPath::handle);
        registrar.playBidirectional(MessageSyncPathReached.TYPE, MessageSyncPathReached.STREAM_CODEC, MessageSyncPathReached::handle);
        registrar.playBidirectional(MessageSwingArm.TYPE, MessageSwingArm.STREAM_CODEC, MessageSwingArm.Handler::handle);
        registrar.playBidirectional(SyncEntityData.TYPE, SyncEntityData.STREAM_CODEC, SyncEntityData::handle);
    }
}
