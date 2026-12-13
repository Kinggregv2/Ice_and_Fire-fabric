package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: LivingChangeTargetEvent (BEHAVIOR_TARGET) that Forge fired in StartAttacking before the ATTACK_TARGET memory is
 * set. lambda$create$3 is the behaviour body (checked with javap against the 26.3 jar).
 */
@Mixin(StartAttacking.class)
public abstract class StartAttackingEventsMixin {

    @Inject(method = "lambda$create$3", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/declarative/MemoryAccessor;set(Ljava/lang/Object;)V"))
    private static void iceandfire$onBehaviorTarget(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Mob body, @Local LivingEntity targetEntity) {
        ServerEvents.fireLivingChangeTarget(body, targetEntity);
    }
}
