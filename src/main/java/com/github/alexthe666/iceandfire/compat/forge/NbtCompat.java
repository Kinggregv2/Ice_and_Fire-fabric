package com.github.alexthe666.iceandfire.compat.forge;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/** UUID helpers removed from vanilla NBT classes; same on-disk format (int[4]) as before. */
public final class NbtCompat {
    private NbtCompat() {
    }

    public static IntArrayTag createUUID(UUID uuid) {
        return new IntArrayTag(UUIDUtil.uuidToIntArray(uuid));
    }

    public static UUID loadUUID(Tag tag) {
        if (tag instanceof IntArrayTag array && array.getAsIntArray().length == 4) {
            return UUIDUtil.uuidFromIntArray(array.getAsIntArray());
        }
        throw new IllegalArgumentException("Expected UUID-Tag to be of type IntArrayTag, but found " + tag);
    }

    public static boolean hasUUID(CompoundTag tag, String key) {
        return tag.get(key) instanceof IntArrayTag array && array.getAsIntArray().length == 4;
    }

    public static @Nullable UUID getUUID(CompoundTag tag, String key) {
        return hasUUID(tag, key) ? loadUUID(tag.get(key)) : null;
    }

    public static void putUUID(CompoundTag tag, String key, UUID uuid) {
        tag.put(key, createUUID(uuid));
    }
}
