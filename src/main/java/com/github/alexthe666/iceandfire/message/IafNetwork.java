package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.compat.forge.NetworkEvent;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Replaces the Forge SimpleChannel. Every original message class is wrapped in a {@link Payload} and can travel in
 * both directions, exactly like the original channel allowed.
 */
public final class IafNetwork {
    private static final Map<Class<?>, Registration<?>> BY_CLASS = new HashMap<>();
    static final List<Registration<?>> REGISTRATIONS = new ArrayList<>();

    private IafNetwork() {
    }

    public record Payload<MSG>(Registration<MSG> registration, MSG message) implements CustomPacketPayload {
        @Override
        public Type<? extends CustomPacketPayload> type() {
            return registration.type;
        }
    }

    public static final class Registration<MSG> {
        final Class<MSG> clazz;
        final CustomPacketPayload.Type<Payload<MSG>> type;
        final StreamCodec<RegistryFriendlyByteBuf, Payload<MSG>> codec;
        final BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler;

        Registration(Class<MSG> clazz, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler) {
            this.clazz = clazz;
            this.type = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(IceAndFire.MODID, clazz.getSimpleName().toLowerCase(Locale.ROOT)));
            this.codec = StreamCodec.of((buf, payload) -> encoder.accept(payload.message(), buf), buf -> new Payload<>(this, decoder.apply(buf)));
            this.handler = handler;
        }

        Payload<MSG> wrap(Object message) {
            return new Payload<>(this, clazz.cast(message));
        }
    }

    public static <MSG> void registerMessage(Class<MSG> clazz, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler) {
        Registration<MSG> registration = new Registration<>(clazz, encoder, decoder, handler);
        BY_CLASS.put(clazz, registration);
        REGISTRATIONS.add(registration);
        PayloadTypeRegistry.serverboundPlay().register(registration.type, registration.codec);
        PayloadTypeRegistry.clientboundPlay().register(registration.type, registration.codec);
        ServerPlayNetworking.registerGlobalReceiver(registration.type, (payload, context) -> {
            NetworkEvent.Context ctx = new NetworkEvent.Context(NetworkEvent.NetworkDirection.PLAY_TO_SERVER, context.player(), context.server()::execute);
            registration.handler.accept(payload.message(), () -> ctx);
        });
    }

    @SuppressWarnings("unchecked")
    public static <MSG> Payload<MSG> wrap(MSG message) {
        Registration<MSG> registration = (Registration<MSG>) BY_CLASS.get(message.getClass());
        if (registration == null) {
            throw new IllegalArgumentException("Unregistered message " + message.getClass());
        }
        return registration.wrap(message);
    }

    public static void sendToPlayer(Object message, ServerPlayer player) {
        ServerPlayNetworking.send(player, wrap(message));
    }
}
