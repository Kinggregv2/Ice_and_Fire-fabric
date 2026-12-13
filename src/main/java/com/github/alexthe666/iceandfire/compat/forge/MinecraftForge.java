package com.github.alexthe666.iceandfire.compat.forge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Tiny event bus for the events Ice and Fire fires for addons (grief, dragon fire, animation events). Other mods can
 * listen with {@code MinecraftForge.EVENT_BUS.addListener(GenericGriefEvent.class, e -> ...)}.
 */
public final class MinecraftForge {
    public static final Bus EVENT_BUS = new Bus();

    private MinecraftForge() {
    }

    public static final class Bus {
        private final List<Listener<?>> listeners = new CopyOnWriteArrayList<>();

        public <E extends Event> void addListener(Class<E> type, Consumer<E> listener) {
            listeners.add(new Listener<>(type, listener));
        }

        /** @return true if the event was canceled, like Forge's IEventBus#post. */
        public boolean post(Event event) {
            for (Listener<?> listener : listeners) {
                listener.accept(event);
            }
            return event.isCancelable() && event.isCanceled();
        }
    }

    private record Listener<E extends Event>(Class<E> type, Consumer<E> consumer) {
        void accept(Event event) {
            if (type.isInstance(event)) {
                consumer.accept(type.cast(event));
            }
        }
    }
}
