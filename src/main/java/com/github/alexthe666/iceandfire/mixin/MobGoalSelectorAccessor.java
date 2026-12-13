package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Port: Mob#goalSelector / Mob#targetSelector were public in 1.20.1 and are protected in 26.3.
 */
@Mixin(Mob.class)
public interface MobGoalSelectorAccessor {
    @Accessor("goalSelector")
    GoalSelector iceandfire$getGoalSelector();

    @Accessor("targetSelector")
    GoalSelector iceandfire$getTargetSelector();
}
