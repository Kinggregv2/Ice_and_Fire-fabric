package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Replacement for Forge's DeferredRegister: entries are collected in declaration order and registered when
 * {@link #register()} is called from the mod initializer.
 */
public final class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modid;
    private final List<Entry<T>> entries = new ArrayList<>();
    private final List<RegistryObject<T>> objects = new ArrayList<>();
    private boolean registered;

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        this.registryKey = registryKey;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        return new DeferredRegister<>(registryKey, modid);
    }

    @SuppressWarnings("unchecked")
    private Registry<T> registry() {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        if (registry == null) {
            throw new IllegalStateException("Unknown registry " + registryKey);
        }
        return registry;
    }

    @SuppressWarnings("unchecked")
    public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
        if (registered) {
            throw new IllegalStateException("Cannot add entries after registration: " + name);
        }
        ResourceKey<T> key = ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(modid, name));
        RegistryObject<T> obj = new RegistryObject<>(registry(), key);
        entries.add(new Entry<>(key, (Supplier<T>) supplier, obj));
        objects.add(obj);
        return (RegistryObject<I>) obj;
    }

    /** Registers every entry, in declaration order. */
    public void register() {
        if (registered) {
            return;
        }
        registered = true;
        Registry<T> registry = registry();
        for (Entry<T> entry : entries) {
            ResourceKey<?> previous = RegistrationContext.current;
            RegistrationContext.current = entry.key;
            try {
                entry.object.value = Registry.register(registry, entry.key, entry.supplier.get());
            } finally {
                RegistrationContext.current = previous;
            }
        }
    }

    public Collection<RegistryObject<T>> getEntries() {
        return Collections.unmodifiableList(objects);
    }

    private record Entry<T>(ResourceKey<T> key, Supplier<T> supplier, RegistryObject<T> object) {
    }
}
