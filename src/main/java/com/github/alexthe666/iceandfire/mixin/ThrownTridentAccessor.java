package com.github.alexthe666.iceandfire.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Port: replaces the access transformer entries for ThrownTrident (ID_LOYALTY, ID_FOIL, dealtDamage) used by
 * EntityTideTrident.
 */
@Mixin(ThrownTrident.class)
public interface ThrownTridentAccessor {

    @Accessor("ID_LOYALTY")
    static EntityDataAccessor<Byte> iceandfire$getIdLoyalty() {
        throw new AssertionError();
    }

    @Accessor("ID_FOIL")
    static EntityDataAccessor<Boolean> iceandfire$getIdFoil() {
        throw new AssertionError();
    }

    @Accessor("dealtDamage")
    boolean iceandfire$getDealtDamage();

    @Accessor("dealtDamage")
    void iceandfire$setDealtDamage(boolean dealtDamage);
}
