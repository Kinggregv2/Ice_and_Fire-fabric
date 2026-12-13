package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Port: PlayerInteractEvent.LeftClickEmpty, fired by Forge in the MISS case of Minecraft#startAttack. */
@Mixin(Minecraft.class)
public abstract class MinecraftLeftClickEmptyMixin {
    @Shadow
    public @Nullable LocalPlayer player;

    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER))
    private void iceandfire$onLeftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
        ServerEvents.fireLeftClickEmpty(this.player);
    }
}
