package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Port: LivingDeathEvent at the start of ServerPlayer#die (it does not call LivingEntity#die). */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEventsMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingDeath(DamageSource source, CallbackInfo ci) {
        if (ServerEvents.fireLivingDeath((ServerPlayer) (Object) this, source)) {
            ci.cancel();
        }
    }
}
