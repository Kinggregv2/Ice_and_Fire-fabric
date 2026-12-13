package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.citadel.server.entity.collision.ICustomCollisions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: on Forge, Entity#collide (getAllowedMovement) was made public by an access transformer and entities that
 * implement {@link ICustomCollisions} (death worms) overrode it to return
 * {@link ICustomCollisions#getAllowedMovementForEntity}. Entity#collide is private in 26.3, so the override is applied here.
 */
@Mixin(Entity.class)
public abstract class CustomCollisionsEntityMixin {

    @Inject(method = "collide", at = @At("HEAD"), cancellable = true)
    private void iceandfire$customCollisions(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if (this instanceof ICustomCollisions) {
            cir.setReturnValue(ICustomCollisions.getAllowedMovementForEntity((Entity) (Object) this, movement));
        }
    }
}
