package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.compat.forge.NetworkEvent;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class IafClientNetwork {
    private IafClientNetwork() {
    }

    public static void registerReceivers() {
        for (IafNetwork.Registration<?> registration : IafNetwork.REGISTRATIONS) {
            register(registration);
        }
    }

    private static <MSG> void register(IafNetwork.Registration<MSG> registration) {
        ClientPlayNetworking.registerGlobalReceiver(registration.type, (payload, context) -> {
            NetworkEvent.Context ctx = new NetworkEvent.Context(NetworkEvent.NetworkDirection.PLAY_TO_CLIENT, null, context.client()::execute);
            registration.handler.accept(payload.message(), () -> ctx);
        });
    }

    public static void sendToServer(Object message) {
        ClientPlayNetworking.send(IafNetwork.wrap(message));
    }
}
