package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the dragon cave locate command tell whether a chunk was already fully generated (saved on disk). */
@Mixin(ChunkMap.class)
public interface ChunkMapExistingChunkAccessor {
    @Invoker("isExistingChunkFull")
    boolean iceandfire$isExistingChunkFull(ChunkPos pos);
}
