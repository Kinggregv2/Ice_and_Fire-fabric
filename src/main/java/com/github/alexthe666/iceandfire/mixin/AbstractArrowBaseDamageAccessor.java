package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Port: AbstractArrow#getBaseDamage was removed in 26.3; the lich skull, hydra arrow... still read the base damage.
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowBaseDamageAccessor {
    @Accessor("baseDamage")
    double iceandfire$getBaseDamage();
}
