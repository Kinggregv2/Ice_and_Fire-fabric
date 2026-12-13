package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Item stacks no longer carry a free-form NBT tag. To keep the original data layout (and behaviour) the old tag is
 * stored in the {@code minecraft:custom_data} component.
 * <ul>
 *     <li>{@code stack.getTag()} (read only) becomes {@link #getTag(ItemStack)} - returns a copy or null</li>
 *     <li>{@code stack.hasTag()} becomes {@link #hasTag(ItemStack)}</li>
 *     <li>{@code stack.setTag(tag)} becomes {@link #setTag(ItemStack, CompoundTag)}</li>
 *     <li>any code that mutates {@code getTag()/getOrCreateTag()} must go through {@link #update(ItemStack, Consumer)}</li>
 * </ul>
 */
public final class ItemNbt {
    private ItemNbt() {
    }

    public static boolean hasTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static @Nullable CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    /** Copy of the tag, empty if absent. Changes are not stored: use {@link #update}. */
    public static CompoundTag getOrEmpty(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        return tag == null ? new CompoundTag() : tag;
    }

    public static void setTag(ItemStack stack, @Nullable CompoundTag tag) {
        if (tag == null) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        }
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> consumer) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, consumer);
    }
}
