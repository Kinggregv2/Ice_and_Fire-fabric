package com.github.alexthe666.iceandfire.citadel.server.entity.collision;

import com.github.alexthe666.iceandfire.pathfinding.raycoms.LegacyWalkNodeEvaluator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;

import java.util.EnumSet;
import java.util.Set;

// Port: extends LegacyWalkNodeEvaluator (WalkNodeEvaluator + the 1.20 evaluateBlockPathType step)
public class CustomCollisionsNodeProcessor extends LegacyWalkNodeEvaluator {

    public CustomCollisionsNodeProcessor() {
    }

    // Port: takes a PathfindingContext instead of a BlockGetter, 26.3 checkNeighbourBlocks needs it
    public static PathType getBlockPathTypeStatic(PathfindingContext context, BlockPos.MutableBlockPos p_237231_1_) {
        BlockGetter p_237231_0_ = context.level();
        int i = p_237231_1_.getX();
        int j = p_237231_1_.getY();
        int k = p_237231_1_.getZ();
        PathType pathnodetype = getNodes(p_237231_0_, p_237231_1_);
        if (pathnodetype == PathType.OPEN && j >= 1) {
            PathType pathnodetype1 = getNodes(p_237231_0_, p_237231_1_.set(i, j - 1, k));
            pathnodetype = pathnodetype1 != PathType.WALKABLE && pathnodetype1 != PathType.OPEN && pathnodetype1 != PathType.WATER && pathnodetype1 != PathType.LAVA ? PathType.WALKABLE : PathType.OPEN;
            // Port: DAMAGE_FIRE -> FIRE, DAMAGE_OTHER -> DAMAGING
            if (pathnodetype1 == PathType.FIRE) {
                pathnodetype = PathType.FIRE;
            }

            if (pathnodetype1 == PathType.DAMAGING) {
                pathnodetype = PathType.DAMAGING;
            }

            if (pathnodetype1 == PathType.STICKY_HONEY) {
                pathnodetype = PathType.STICKY_HONEY;
            }
        }

        if (pathnodetype == PathType.WALKABLE) {
            pathnodetype = checkNeighbourBlocks(context, i, j, k, pathnodetype);
        }

        return pathnodetype;
    }


    protected static PathType getNodes(BlockGetter p_237238_0_, BlockPos p_237238_1_) {
        BlockState blockstate = p_237238_0_.getBlockState(p_237238_1_);
        // Port: Forge's IForgeBlockState#getBlockPathType hook (lava -> LAVA, burning -> DAMAGE_FIRE) does not exist;
        // getPathTypeFromState already returns LAVA / FIRE for those blocks.
        if (blockstate.isAir()) {
            return PathType.OPEN;
        } else if (blockstate.getBlock() == Blocks.BAMBOO) {
            return PathType.OPEN;
        } else {
            return getPathTypeFromState(p_237238_0_, p_237238_1_);
        }
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        return getBlockPathTypeStatic(context, new BlockPos.MutableBlockPos(x, y, z));
    }

    /*
     * Port: 1.20 overrode WalkNodeEvaluator#evaluateBlockPathType(BlockGetter, BlockPos mobPos, BlockPathTypes), which
     * was called for every block inside the mob's bounding box with the mob's own position. In 26.3 that step is inlined
     * into getPathTypeWithinMobBB, so the loop is reproduced here calling evaluateBlockPathType.
     */
    @Override
    public Set<PathType> getPathTypeWithinMobBB(PathfindingContext context, int x, int y, int z) {
        EnumSet<PathType> blockTypes = EnumSet.noneOf(PathType.class);
        this.getBlockPathTypes(context, x, y, z, blockTypes, PathType.BLOCKED, this.mob.blockPosition());
        return blockTypes;
    }

    @Override
    protected PathType evaluateBlockPathType(PathfindingContext context, BlockPos pos, PathType nodeType) {
        BlockGetter world = context.level();
        BlockState state = world.getBlockState(pos);
        return ((ICustomCollisions) this.mob).canPassThrough(pos, state, state.getBlockSupportShape(world, pos)) ? PathType.OPEN : super.evaluateBlockPathType(context, pos, nodeType);
    }
}
