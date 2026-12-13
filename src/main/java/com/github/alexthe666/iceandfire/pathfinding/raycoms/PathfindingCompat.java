package com.github.alexthe666.iceandfire.pathfinding.raycoms;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Port: re-implementations of 1.20.1 vanilla / Forge block helpers used by the pathfinding code that no longer exist.
 */
public final class PathfindingCompat {

    private PathfindingCompat() {
    }

    /**
     * 1.20.1 BlockStateBase#blocksMotion (removed in 1.20.2+).
     */
    public static boolean blocksMotion(final BlockState state) {
        final Block block = state.getBlock();
        return block != Blocks.COBWEB && block != Blocks.BAMBOO_SAPLING && state.isSolid();
    }

    /**
     * Forge IForgeBlock#isLadder default implementation.
     */
    public static boolean isLadder(final BlockState state, final LevelReader level, final BlockPos pos, final @Nullable LivingEntity entity) {
        return state.is(BlockTags.CLIMBABLE);
    }

    /**
     * Forge {@code state.getBlockPathType(level, pos, null)} followed by {@code BlockPathTypes#getDanger() != null}:
     * the Forge default returns LAVA for lava and DAMAGE_FIRE for burning blocks (both have a danger type) and null otherwise.
     */
    public static boolean hasForgeDangerPathType(final BlockState state) {
        return state.is(Blocks.LAVA) || state.is(BlockTags.FIRE);
    }
}
