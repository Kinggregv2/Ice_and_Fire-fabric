package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.CombatTracker;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Port: CombatTracker#getMostSignificantFall is private in 26.3 (used by ServerEvents#onEntityDie). */
@Mixin(CombatTracker.class)
public interface CombatTrackerAccessor {
    @Invoker("getMostSignificantFall")
    @Nullable CombatEntry iceandfire$getMostSignificantFall();
}
