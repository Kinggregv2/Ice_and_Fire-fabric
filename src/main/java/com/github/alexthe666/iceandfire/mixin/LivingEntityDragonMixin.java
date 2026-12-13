package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: {@code LivingEntity#handleRelativeFrictionAndCalculateMovement} became private. Dragons controlled by the
 * player flight move helper used to override it and return the input unchanged.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDragonMixin {
    @Inject(method = "handleRelativeFrictionAndCalculateMovement", at = @At("HEAD"), cancellable = true)
    private void iceandfire$dragonFriction(final Vec3 input, final float friction, final CallbackInfoReturnable<Vec3> callback) {
        if ((Object) this instanceof EntityDragonBase dragon && dragon.skipRelativeFrictionMovement()) {
            callback.setReturnValue(input);
        }
    }
}
