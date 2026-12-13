package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.event.ClientEvents;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: the client handler of Forge's EntityMountEvent (mounting in Entity#startRiding, dismounting in
 * Entity#removeVehicle).
 */
@Mixin(Entity.class)
public abstract class EntityClientMountMixin {
    @Shadow
    public abstract Entity getVehicle();

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("RETURN"))
    private void iceandfire$onMount(Entity entityToRide, boolean force, boolean sendEventAndTriggers, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (cir.getReturnValue() && self.level().isClientSide()) {
            ClientEvents.INSTANCE.onEntityMount(self, entityToRide, false);
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void iceandfire$onDismount(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        Entity vehicle = this.getVehicle();
        if (vehicle != null && self.level().isClientSide()) {
            ClientEvents.INSTANCE.onEntityMount(self, vehicle, true);
        }
    }
}
