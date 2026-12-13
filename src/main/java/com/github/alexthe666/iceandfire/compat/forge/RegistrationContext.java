package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Since 1.21.2 items and blocks must know their registry key while they are constructed. The original code creates
 * its {@code Properties} inside constructors, so {@link DeferredRegister} publishes the key being registered here and
 * the {@code itemProps()} / {@code blockProps()} factories attach it.
 */
public final class RegistrationContext {
    static ResourceKey<?> current;

    private RegistrationContext() {
    }

    @SuppressWarnings("unchecked")
    private static <T> ResourceKey<T> currentKey(ResourceKey<? extends net.minecraft.core.Registry<T>> registry) {
        if (current == null) {
            throw new IllegalStateException("Properties created outside of registration");
        }
        if (current.isFor(registry)) {
            return (ResourceKey<T>) current;
        }
        // e.g. a BlockItem created while registering its block: same name, other registry
        return ResourceKey.create(registry, current.identifier());
    }

    public static Item.Properties itemProps() {
        return new Item.Properties().setId(currentKey(Registries.ITEM));
    }

    public static BlockBehaviour.Properties blockProps() {
        return BlockBehaviour.Properties.of().setId(currentKey(Registries.BLOCK));
    }

    public static BlockBehaviour.Properties blockPropsCopy(BlockBehaviour block) {
        return BlockBehaviour.Properties.ofFullCopy(block).setId(currentKey(Registries.BLOCK));
    }

    public static BlockBehaviour.Properties blockPropsLegacyCopy(BlockBehaviour block) {
        return BlockBehaviour.Properties.ofLegacyCopy(block).setId(currentKey(Registries.BLOCK));
    }

    public static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("iceandfire", name));
    }

    public static Block.Properties ofBlock() {
        return blockProps();
    }
}
