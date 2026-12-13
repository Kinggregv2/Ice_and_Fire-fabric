package com.github.alexthe666.iceandfire.world.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

/**
 * Port: vanilla removed FeaturePlaceContext in 26.x ({@code Feature#place} now takes the values directly).
 * This record keeps the original feature code shape.
 */
public record FeaturePlaceContext(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
}
