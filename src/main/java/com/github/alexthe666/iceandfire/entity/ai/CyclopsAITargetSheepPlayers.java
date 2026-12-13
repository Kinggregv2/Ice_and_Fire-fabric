package com.github.alexthe666.iceandfire.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class CyclopsAITargetSheepPlayers<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {

    public CyclopsAITargetSheepPlayers(Mob goalOwnerIn, Class<T> targetClassIn, boolean checkSight) {
        super(goalOwnerIn, targetClassIn, 0, checkSight, true, new TargetingConditions.Selector() {
            // Port: 26.3 target selectors are TargetingConditions.Selector (target, level)
            @Override
            public boolean test(LivingEntity livingEntity, ServerLevel level) {
                return false; //TODO Sheep hunt cyclops
            }
        });
        this.setFlags(EnumSet.of(Flag.TARGET));

    }


}