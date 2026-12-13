package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.entity.AgeableMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: {@link AgeableMob#isBaby()} became final. Dragons used to override it with their own growth stage
 * ({@code getDragonStage() < 2}).
 */
@Mixin(AgeableMob.class)
public abstract class AgeableMobMixin {
    @Inject(method = "isBaby", at = @At("HEAD"), cancellable = true)
    private void iceandfire$dragonIsBaby(final CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof EntityDragonBase dragon) {
            callback.setReturnValue(dragon.isDragonBaby());
        }
    }
}
