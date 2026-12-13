package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.compat.forge.NetworkEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

public record SyncEntityData(int entityId, CompoundTag tag) {
    public static void encode(final SyncEntityData message, final FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityId);
        buffer.writeNbt(message.tag);
    }

    public static SyncEntityData decode(final FriendlyByteBuf buffer) {
        return new SyncEntityData(buffer.readInt(), buffer.readNbt());
    }

    public static void handle(final SyncEntityData message, final Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        if (context.getDirection() == NetworkEvent.NetworkDirection.PLAY_TO_CLIENT) {
            context.enqueueWork(() -> {
                Player localPlayer = CapabilityHandler.getLocalPlayer();

                if (localPlayer != null) {
                    net.minecraft.world.entity.Entity target = localPlayer.level().getEntity(message.entityId);
                    if (target != null) EntityDataProvider.getCapability(target).ifPresent(data -> data.deserialize(message.tag));
                }
            });
        }

        context.setPacketHandled(true);
    }
}
