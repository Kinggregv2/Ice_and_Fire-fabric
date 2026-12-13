package com.github.alexthe666.iceandfire.client.render.compat;

import com.github.alexthe666.iceandfire.entity.EntityCyclops;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexSentinel;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Port: Forge's {@code IForgeEntity#shouldRiderSit()} (default true) does not exist in 26.3; the Ice and Fire mobs
 * that override it are checked here.
 */
public final class RiderSit {
    private RiderSit() {
    }

    public static boolean shouldRiderSit(@Nullable Entity vehicle) {
        if (vehicle instanceof EntityDragonBase dragon) {
            return dragon.shouldRiderSit();
        }
        if (vehicle instanceof EntityCyclops cyclops) {
            return cyclops.shouldRiderSit();
        }
        if (vehicle instanceof EntityMyrmexSentinel sentinel) {
            return sentinel.shouldRiderSit();
        }
        return true;
    }

    /**
     * Forge: {@code entity.isPassenger() && (entity.getVehicle() != null && entity.getVehicle().shouldRiderSit())}
     */
    public static boolean shouldSit(Entity entity) {
        return entity.isPassenger() && (entity.getVehicle() != null && shouldRiderSit(entity.getVehicle()));
    }
}
