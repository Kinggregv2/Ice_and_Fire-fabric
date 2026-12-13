package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Lazy handle to a registered object, replacing Forge's RegistryObject.
 */
public final class RegistryObject<T> implements Supplier<T> {
    private final ResourceKey<T> key;
    private final Registry<T> registry;
    T value;

    RegistryObject(Registry<T> registry, ResourceKey<T> key) {
        this.registry = registry;
        this.key = key;
    }

    @Override
    public T get() {
        return Objects.requireNonNull(value, () -> "Registry object not present: " + key);
    }

    public boolean isPresent() {
        return value != null;
    }

    public Identifier getId() {
        return key.identifier();
    }

    public ResourceKey<T> getKey() {
        return key;
    }

    public Holder<T> getHolder() {
        return registry.wrapAsHolder(get());
    }
}
