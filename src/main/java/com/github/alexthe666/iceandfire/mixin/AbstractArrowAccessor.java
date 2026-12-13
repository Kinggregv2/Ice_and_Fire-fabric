package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Port: AbstractArrow#setPierceLevel became private; EntityTideTrident sets it like the 1.20.1 code did.
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {

    @Invoker("setPierceLevel")
    void iceandfire$setPierceLevel(byte pierceLevel);
}
