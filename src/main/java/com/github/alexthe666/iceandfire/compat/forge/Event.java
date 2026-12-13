package com.github.alexthe666.iceandfire.compat.forge;

/** Base class for the mod's own cancelable API events (see {@link MinecraftForge#EVENT_BUS}). */
public class Event {
    private boolean canceled;

    public boolean isCancelable() {
        return getClass().isAnnotationPresent(Cancelable.class);
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        if (!isCancelable()) {
            throw new UnsupportedOperationException("Attempted to cancel a non-cancelable event " + getClass().getName());
        }
        this.canceled = canceled;
    }
}
