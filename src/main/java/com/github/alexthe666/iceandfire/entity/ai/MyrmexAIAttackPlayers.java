package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class MyrmexAIAttackPlayers extends NearestAttackableTargetGoal {

    private final EntityMyrmexBase myrmex;

    @SuppressWarnings("unchecked")
    public MyrmexAIAttackPlayers(EntityMyrmexBase myrmex) {
        // Port: 26.3 target selectors are TargetingConditions.Selector (target, level)
        super(myrmex, Player.class, 10, true, true, new TargetingConditions.Selector() {

            @Override
            public boolean test(LivingEntity entity, ServerLevel level) {
                return entity != null && (myrmex.getHive() == null
                    || myrmex.getHive().isPlayerReputationLowEnoughToFight(entity.getUUID()));
            }
        });
        this.myrmex = myrmex;
    }

    @Override
    public boolean canUse() {
        return myrmex.shouldHaveNormalAI() && super.canUse();
    }
}
