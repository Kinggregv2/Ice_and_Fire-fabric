package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class CapabilityHandler {

    public static void register() {
        EntityDataProvider.init();
        // EntityJoinLevelEvent
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> syncEntityData(entity));
        // PlayerEvent.StartTracking
        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> {
            if (trackedEntity instanceof LivingEntity target) {
                EntityDataProvider.getCapability(target).ifPresent(data -> IceAndFire.sendMSGToPlayer(new SyncEntityData(target.getId(), data.serialize()), player));
            }
        });
        // LivingTickEvent is fired from LivingEntityMixin (see tickData)
    }

    /** Called at the start of every LivingEntity#tick on both sides, like Forge's LivingTickEvent. */
    public static void tickData(final LivingEntity entity) {
        EntityDataProvider.getCapability(entity).ifPresent(data -> data.tick(entity));
    }

    public static void syncEntityData(final Entity entity) {
        if (entity.level().isClientSide() || !(entity instanceof LivingEntity)) {
            return;
        }
        EntityDataProvider.getCapability(entity).ifPresent(data -> sendToTracking(entity, new SyncEntityData(entity.getId(), data.serialize())));
    }

    /** PacketDistributor.TRACKING_ENTITY(_AND_SELF) */
    public static void sendToTracking(final Entity entity, final Object message) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            IceAndFire.sendMSGToPlayer(message, player);
        }
        if (entity instanceof ServerPlayer self) {
            IceAndFire.sendMSGToPlayer(message, self);
        }
    }

    public static @Nullable Player getLocalPlayer() {
        return IceAndFire.PROXY.getClientSidePlayer();
    }
}
