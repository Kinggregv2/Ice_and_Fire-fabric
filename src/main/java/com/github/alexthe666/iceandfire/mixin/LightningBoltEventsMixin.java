package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Port: EntityStruckByLightningEvent; a canceled event skips Entity#thunderHit. */
@Mixin(LightningBolt.class)
public abstract class LightningBoltEventsMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"))
    private void iceandfire$onStruckByLightning(Entity entity, ServerLevel level, LightningBolt bolt, Operation<Void> original) {
        if (!ServerEvents.fireStruckByLightning(entity, bolt)) {
            original.call(entity, level, bolt);
        }
    }
}
