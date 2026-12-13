package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.util.ISyncMount;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Port: since 1.21 {@code Entity#startRiding} refuses vehicles whose type cannot be saved on the server, which
 * includes players. Baby dragons (and other ISyncMount mobs, see MessageStartRidingMob) ride the player like in 1.20.
 */
@Mixin(Entity.class)
public abstract class EntityRidePlayerMixin {
    @WrapOperation(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;canSerialize()Z"))
    private boolean iceandfire$allowRidingPlayers(final EntityType<?> type, final Operation<Boolean> original, final Entity entityToRide) {
        if ((Object) this instanceof ISyncMount && entityToRide instanceof Player) {
            return true;
        }
        return original.call(type);
    }
}
