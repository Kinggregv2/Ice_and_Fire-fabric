package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Port: Forge's player hooks (AttackEntityEvent, LivingAttackEvent, LivingHurtEvent) at their 1.20.1 positions. */
@Mixin(Player.class)
public abstract class PlayerEventsMixin {

    // AttackEntityEvent: ForgeHooks.onPlayerAttackTarget at the start of Player#attack, both sides
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onAttackEntity(Entity entity, CallbackInfo ci) {
        if (ServerEvents.fireAttackEntity((Player) (Object) this, entity)) {
            ci.cancel();
        }
    }

    // LivingAttackEvent: ForgeHooks.onPlayerAttack at the start of Player#hurt
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingAttack(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (ServerEvents.fireLivingAttack((Player) (Object) this, source, damage)) {
            cir.setReturnValue(false);
        }
    }

    // LivingHurtEvent: Player#actuallyHurt after the invulnerability check (Player does not call super)
    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingHurt(ServerLevel level, DamageSource source, float dmg, CallbackInfo ci, @Local(argsOnly = true) LocalFloatRef dmgRef) {
        Player self = (Player) (Object) this;
        if (!self.isInvulnerableTo(level, source)) {
            float amount = ServerEvents.fireLivingHurt(self, source, dmgRef.get());
            dmgRef.set(amount);
            if (amount <= 0) {
                ci.cancel();
            }
        }
    }
}
