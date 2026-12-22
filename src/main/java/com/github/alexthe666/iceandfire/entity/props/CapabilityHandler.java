package com.github.alexthe666.iceandfire.entity.props;

import net.neoforged.fml.common.EventBusSubscriber;
import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber
public class CapabilityHandler {
    @SubscribeEvent
    public static void handleInitialSync(final EntityJoinLevelEvent event) {
        // TODO :: only sync if values are not the default values?
        syncEntityData(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(final PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof LivingEntity target && event.getEntity() instanceof ServerPlayer serverPlayer) {
            EntityDataProvider.getCapability(target).ifPresent(data -> IceAndFire.sendMSGToPlayer(new SyncEntityData(target.getId(), data.serialize()), serverPlayer));
        }
    }

    @SubscribeEvent
    public static void tickData(final EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity living) {
            EntityDataProvider.getCapability(living).ifPresent(data -> data.tick(living));
        }
    }

    public static void syncEntityData(final Entity entity) {
        if (entity.level().isClientSide() || !(entity instanceof LivingEntity)) {
            return;
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            EntityDataProvider.getCapability(entity).ifPresent(data -> PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new SyncEntityData(entity.getId(), data.serialize())));
        } else {
            EntityDataProvider.getCapability(entity).ifPresent(data -> PacketDistributor.sendToPlayersTrackingEntity(entity, new SyncEntityData(entity.getId(), data.serialize())));
        }
    }

    public static @Nullable Player getLocalPlayer() {
        return IceAndFire.PROXY.getClientSidePlayer();
    }
}
