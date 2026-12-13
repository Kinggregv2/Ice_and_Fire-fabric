package com.github.alexthe666.iceandfire.pathfinding.raycoms;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.EnumSet;

/**
 * Port: WalkNodeEvaluator with the 1.20.1 {@code getBlockPathType(BlockGetter, x, y, z, Mob)} /
 * {@code getBlockPathTypes} / {@code evaluateBlockPathType} methods. In 26.3 the replacement
 * ({@code getPathTypeOfMob}) reads {@code this.mob}, which is null outside of path computation, while the 1.20 method
 * used the mob passed as argument. Navigators call it from canMoveDirectly while following a path, so the old logic is kept.
 */
public class LegacyWalkNodeEvaluator extends WalkNodeEvaluator {

    public PathType getBlockPathType(CollisionGetter level, int x, int y, int z, Mob mob) {
        PathfindingContext context = new PathfindingContext(level, mob);
        EnumSet<PathType> enumset = EnumSet.noneOf(PathType.class);
        PathType blockpathtypes = PathType.BLOCKED;
        blockpathtypes = this.getBlockPathTypes(context, x, y, z, enumset, blockpathtypes, mob.blockPosition());
        if (enumset.contains(PathType.FENCE)) {
            return PathType.FENCE;
        } else if (enumset.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL;
        } else {
            PathType blockpathtypes1 = PathType.BLOCKED;

            for (PathType blockpathtypes2 : enumset) {
                if (mob.getPathfindingMalus(blockpathtypes2) < 0.0F) {
                    return blockpathtypes2;
                }

                if (mob.getPathfindingMalus(blockpathtypes2) >= mob.getPathfindingMalus(blockpathtypes1)) {
                    blockpathtypes1 = blockpathtypes2;
                }
            }

            return blockpathtypes == PathType.OPEN && mob.getPathfindingMalus(blockpathtypes1) == 0.0F && this.entityWidth <= 1 ? PathType.OPEN : blockpathtypes1;
        }
    }

    public PathType getBlockPathTypes(PathfindingContext context, int x, int y, int z, EnumSet<PathType> types, PathType type, BlockPos pos) {
        for (int i = 0; i < this.entityWidth; ++i) {
            for (int j = 0; j < this.entityHeight; ++j) {
                for (int k = 0; k < this.entityDepth; ++k) {
                    int l = i + x;
                    int i1 = j + y;
                    int j1 = k + z;
                    PathType blockpathtypes = this.getPathType(context, l, i1, j1);
                    blockpathtypes = this.evaluateBlockPathType(context, pos, blockpathtypes);
                    if (i == 0 && j == 0 && k == 0) {
                        type = blockpathtypes;
                    }

                    types.add(blockpathtypes);
                }
            }
        }

        return type;
    }

    protected PathType evaluateBlockPathType(PathfindingContext context, BlockPos pos, PathType pathTypes) {
        boolean flag = this.canPassDoors();
        if (pathTypes == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && flag) {
            pathTypes = PathType.WALKABLE_DOOR;
        }

        if (pathTypes == PathType.DOOR_OPEN && !flag) {
            pathTypes = PathType.BLOCKED;
        }

        if (pathTypes == PathType.RAIL && !(context.getBlockState(pos).getBlock() instanceof BaseRailBlock) && !(context.getBlockState(pos.below()).getBlock() instanceof BaseRailBlock)) {
            pathTypes = PathType.UNPASSABLE_RAIL;
        }

        return pathTypes;
    }
}
