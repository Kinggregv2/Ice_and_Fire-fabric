package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.compat.forge.NetworkEvent;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class MessageHandler {

    public MessageHandler() {
    }

    /** The original wrapped handlers in DistExecutor; Fabric already delivers on the correct side. */
    public static <MSG> BiConsumer<MSG, Supplier<NetworkEvent.Context>> handle(BiConsumer<MSG, Supplier<NetworkEvent.Context>> messageConsumer) {
        return (msg, ctx) -> ctx.get().enqueueWork(() -> messageConsumer.accept(msg, ctx));
    }
}
