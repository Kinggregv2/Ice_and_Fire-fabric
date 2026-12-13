package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import net.minecraft.world.entity.AgeableMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: AgeableMob#isBaby is final in 26.3. In 1.20.1 EntityMyrmexBase overrode it (growth stage < 2);
 * redirect the call to the myrmex logic so vanilla code (voice pitch, age scale...) sees the same value.
 */
@Mixin(AgeableMob.class)
public abstract class AgeableMobMyrmexBabyMixin {
    @Inject(method = "isBaby", at = @At("HEAD"), cancellable = true)
    private void iceandfire$myrmexIsBaby(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EntityMyrmexBase myrmex) {
            cir.setReturnValue(myrmex.isMyrmexBaby());
        }
    }
}
