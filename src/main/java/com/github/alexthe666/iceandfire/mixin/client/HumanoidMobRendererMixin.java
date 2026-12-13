package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.render.compat.RiderSit;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: Forge's IForgeEntity#shouldRiderSit: riders of dragons, cyclopes and myrmex sentinels do not use the sitting
 * pose (Forge set model.riding = isPassenger && vehicle.shouldRiderSit()). Used for players (AvatarRenderer) and all
 * humanoid mobs.
 */
@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void iceandfire$shouldRiderSit(LivingEntity entity, HumanoidRenderState state, float partialTicks, ItemModelResolver itemModelResolver, CallbackInfo ci) {
        state.isPassenger = RiderSit.shouldSit(entity);
    }
}
