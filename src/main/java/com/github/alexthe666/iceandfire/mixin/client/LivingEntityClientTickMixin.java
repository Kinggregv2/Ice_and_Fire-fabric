package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.event.ClientEvents;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: the client handler of Forge's LivingEvent.LivingTickEvent (first thing in LivingEntity#tick). Only the client
 * level is handled here, the original handler did nothing on the server side.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityClientTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void iceandfire$clientLivingTick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            ClientEvents.INSTANCE.onLivingUpdate(self);
        }
    }
}
