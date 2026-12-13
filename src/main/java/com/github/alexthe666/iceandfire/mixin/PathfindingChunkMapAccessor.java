package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Port: replaces the Forge access transformer entry that made ChunkMap#getVisibleChunkIfPresent public.
 * Used by the pathfinding ChunkCache.
 */
@Mixin(ChunkMap.class)
public interface PathfindingChunkMapAccessor {
    @Invoker("getVisibleChunkIfPresent")
    @Nullable ChunkHolder iceandfire$getVisibleChunkIfPresent(long key);
}
