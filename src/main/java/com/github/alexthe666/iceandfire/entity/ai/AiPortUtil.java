package com.github.alexthe666.iceandfire.entity.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Port: helpers for vanilla methods that were removed after 1.20.1.
 */
public final class AiPortUtil {
    private AiPortUtil() {
    }

    /**
     * Port: copy of the removed 1.20.1 {@code BlockStateBase#blocksMotion()}.
     */
    public static boolean blocksMotion(BlockState state) {
        Block block = state.getBlock();
        return block != Blocks.COBWEB && block != Blocks.BAMBOO_SAPLING && state.isSolid();
    }

    /**
     * Port: 1.20.1 {@code Mob#getPerceivedTargetDistanceSquareForMeleeAttack} (removed in 1.20.2), which
     * {@code MeleeAttackGoal#tick} used to pass to {@code checkAndPerformAttack(target, distance)}.
     */
    public static double getPerceivedTargetDistanceSquareForMeleeAttack(Mob mob, LivingEntity target) {
        Entity vehicle = target.getVehicle();
        Vec3 reference = vehicle != null ? vehicle.position() : target.position();
        return Math.max(mob.distanceToSqr(reference), mob.distanceToSqr(target.position()));
    }

    /**
     * Port: 1.20.1 {@code MeleeAttackGoal#getAttackReachSqr} (removed in 1.20.2).
     */
    public static double getAttackReachSqr(Mob mob, LivingEntity attackTarget) {
        return mob.getBbWidth() * 2.0F * mob.getBbWidth() * 2.0F + attackTarget.getBbWidth();
    }
}
