package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.render.compat.RiderSit;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: Forge's LivingEntityRenderer used shouldSit (= isPassenger && vehicle.shouldRiderSit()) for the walk animation
 * and the body rotation; riders of mobs that return false for shouldRiderSit keep animating like standing entities.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void iceandfire$shouldRiderSit(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity.isPassenger() && !RiderSit.shouldSit(entity)) {
            float headRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
            state.bodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
            state.yRot = Mth.wrapDegrees(headRot - state.bodyRot);
            if (state.isUpsideDown) {
                state.yRot *= -1.0F;
            }
            if (entity.isAlive()) {
                state.walkAnimationPos = entity.walkAnimation.position(partialTicks);
                state.walkAnimationSpeed = entity.walkAnimation.speed(partialTicks);
            }
        }
    }
}
