package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Port: 1.20.1's public LivingEntity#swingTime became the private SwingState. */
@Mixin(LivingEntity.class)
public interface LivingEntitySwingAccessor {
    @Accessor("swingState")
    LivingEntity.SwingState iceandfire$getSwingState();
}
