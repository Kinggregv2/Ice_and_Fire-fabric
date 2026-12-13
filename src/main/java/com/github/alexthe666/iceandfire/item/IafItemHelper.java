package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.entity.LivingEntity;

/**
 * Port helpers for vanilla methods whose signature changed.
 */
public final class IafItemHelper {
    private IafItemHelper() {
    }

    /**
     * Port: {@code LivingEntity#knockback(double, double, double)} needs a damage source (only used for events) and
     * damage since 1.21; a generic source and 0 damage keep the old behaviour.
     */
    public static void knockback(LivingEntity target, double strength, double x, double z) {
        target.knockback(strength, x, z, target.damageSources().generic(), 0.0F);
    }
}
