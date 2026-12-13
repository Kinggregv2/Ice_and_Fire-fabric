package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.entity.EntityCyclops;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.jetbrains.annotations.NotNull;

public class CyclopsAIAttackMelee extends MeleeAttackGoal {

    public CyclopsAIAttackMelee(EntityCyclops creature, double speedIn, boolean useLongMemory) {
        super(creature, speedIn, useLongMemory);
    }

    // Port: 26.3 MeleeAttackGoal#checkAndPerformAttack no longer receives the distance; compute it like 1.20.1 did
    @Override
    protected void checkAndPerformAttack(@NotNull LivingEntity entity) {
        this.checkAndPerformAttack(entity, AiPortUtil.getPerceivedTargetDistanceSquareForMeleeAttack(this.mob, entity));
    }

    protected void checkAndPerformAttack(@NotNull LivingEntity entity, double distance) {
        final double d0 = AiPortUtil.getAttackReachSqr(this.mob, entity);
        if (isCyclopsBlinded() && distance >= 36D) {
            this.stop();
            return;
        }
        if (distance <= d0) {
            this.mob.swingForAttack(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(getServerLevel(this.mob), entity);
        }
    }

    private boolean isCyclopsBlinded() {
        return this.mob instanceof EntityCyclops && ((EntityCyclops) this.mob).isBlinded();
    }
}
