package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Port: Mob#goalSelector is protected in 26.3 (Forge 1.20.1 made it public via access transformer). */
@Mixin(Mob.class)
public interface MobGoalSelectorAccessor {
    @Accessor("goalSelector")
    GoalSelector iceandfire$getGoalSelector();
}
