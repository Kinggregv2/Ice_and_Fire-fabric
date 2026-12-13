package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Minimal stand-in for Forge's NetworkEvent so the original message handlers keep their structure.
 */
public final class NetworkEvent {
    private NetworkEvent() {
    }

    public static final class Context {
        private final NetworkDirection direction;
        private final @Nullable ServerPlayer sender;
        private final Consumer<Runnable> executor;

        public Context(NetworkDirection direction, @Nullable ServerPlayer sender, Consumer<Runnable> executor) {
            this.direction = direction;
            this.sender = sender;
            this.executor = executor;
        }

        public void enqueueWork(Runnable runnable) {
            executor.accept(runnable);
        }

        /** The player that sent the packet, only set for packets received by the server. */
        public @Nullable ServerPlayer getSender() {
            return sender;
        }

        public NetworkDirection getDirection() {
            return direction;
        }

        public void setPacketHandled(boolean handled) {
        }
    }

    public enum NetworkDirection {
        PLAY_TO_SERVER(LogicalSide.SERVER),
        PLAY_TO_CLIENT(LogicalSide.CLIENT);

        private final LogicalSide receptionSide;

        NetworkDirection(LogicalSide receptionSide) {
            this.receptionSide = receptionSide;
        }

        public LogicalSide getReceptionSide() {
            return receptionSide;
        }
    }

    public enum LogicalSide {
        CLIENT,
        SERVER;

        public boolean isClient() {
            return this == CLIENT;
        }

        public boolean isServer() {
            return this == SERVER;
        }
    }
}
