package com.github.alexthe666.iceandfire.entity.util;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;

import java.util.ArrayList;
import java.util.List;

/**
 * Port: {@link SimpleContainer} lost its listener list (addListener/removeListener/ContainerListener) after 1.20.
 * This subclass restores it so mobs with an inventory are notified from {@link #setChanged()} exactly like before.
 */
public class ListenableContainer extends SimpleContainer {
    private List<ContainerListener> listeners;

    public ListenableContainer(int size) {
        super(size);
    }

    public void addListener(ContainerListener listener) {
        if (this.listeners == null) {
            this.listeners = new ArrayList<>();
        }
        this.listeners.add(listener);
    }

    public void removeListener(ContainerListener listener) {
        if (this.listeners != null) {
            this.listeners.remove(listener);
        }
    }

    @Override
    public void setChanged() {
        if (this.listeners != null) {
            for (ContainerListener listener : this.listeners) {
                listener.containerChanged(this);
            }
        }
    }

    /** Same contract as the removed {@code net.minecraft.world.ContainerListener}. */
    public interface ContainerListener {
        void containerChanged(Container container);
    }
}
