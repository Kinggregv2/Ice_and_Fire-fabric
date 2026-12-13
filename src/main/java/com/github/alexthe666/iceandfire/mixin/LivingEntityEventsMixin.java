package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.IafDropCapture;
import com.github.alexthe666.iceandfire.entity.props.CapabilityHandler;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Port: fires the Forge LivingEntity events Ice and Fire listens to (see ServerEvents / CapabilityHandler) at the
 * places Forge 1.20.1 fired them.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin implements IafDropCapture {

    @Shadow
    protected int useItemRemaining;

    @Unique
    private @Nullable List<ItemEntity> iceandfire$capturedDrops;

    @Override
    public @Nullable List<ItemEntity> iceandfire$getCapturedDrops() {
        return iceandfire$capturedDrops;
    }

    @Shadow
    public abstract boolean isInvulnerableTo(ServerLevel level, DamageSource source);

    // LivingEvent.LivingTickEvent: first thing in LivingEntity#tick, both sides
    @Inject(method = "tick", at = @At("HEAD"))
    private void iceandfire$onLivingTick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        CapabilityHandler.tickData(self);
        ServerEvents.fireLivingTick(self);
    }

    // LivingAttackEvent: start of LivingEntity#hurt (players fire it from PlayerEventsMixin instead, like ForgeHooks.onLivingAttack)
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingAttack(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player) && ServerEvents.fireLivingAttack(self, source, damage)) {
            cir.setReturnValue(false);
        }
    }

    // LivingHurtEvent: in actuallyHurt after the invulnerability check, before armor absorption
    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingHurt(ServerLevel level, DamageSource source, float dmg, CallbackInfo ci, @Local(argsOnly = true) LocalFloatRef dmgRef) {
        if (!this.isInvulnerableTo(level, source)) {
            float amount = ServerEvents.fireLivingHurt((LivingEntity) (Object) this, source, dmgRef.get());
            dmgRef.set(amount);
            if (amount <= 0) {
                ci.cancel();
            }
        }
    }

    // LivingFallEvent: start of LivingEntity#causeFallDamage, may change the damage multiplier
    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true)
    private float iceandfire$onLivingFall(float damageModifier, @Local(argsOnly = true) double fallDistance) {
        return ServerEvents.fireLivingFall((LivingEntity) (Object) this, fallDistance, damageModifier);
    }

    // LivingDeathEvent: start of LivingEntity#die (ServerPlayer overrides die without super, see ServerPlayerEventsMixin)
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onLivingDeath(DamageSource source, CallbackInfo ci) {
        if (ServerEvents.fireLivingDeath((LivingEntity) (Object) this, source)) {
            ci.cancel();
        }
    }

    // LivingDropsEvent: Forge captured every drop of dropAllDeathLoot and posted the event at its end
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void iceandfire$startCaptureDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        this.iceandfire$capturedDrops = new ArrayList<>();
    }

    @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
    private void iceandfire$fireLivingDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        List<ItemEntity> drops = this.iceandfire$capturedDrops;
        this.iceandfire$capturedDrops = null;
        if (drops != null && !ServerEvents.fireLivingDrops((LivingEntity) (Object) this, source, drops)) {
            drops.forEach(level::addFreshEntity);
        }
    }

    // LivingEntity#drop (used by Inventory#dropAll for players) adds to the capture list like Forge's ServerPlayer#drop
    @WrapOperation(method = "drop", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean iceandfire$captureDrop(Level level, Entity entity, Operation<Boolean> original) {
        if (this.iceandfire$capturedDrops != null && entity instanceof ItemEntity itemEntity) {
            this.iceandfire$capturedDrops.add(itemEntity);
            return true;
        }
        return original.call(level, entity);
    }

    // LivingEntityUseItemEvent.Tick: start of LivingEntity#updateUsingItem
    @Inject(method = "updateUsingItem", at = @At("HEAD"))
    private void iceandfire$onItemUseTick(ItemStack useItem, CallbackInfo ci) {
        if (!useItem.isEmpty()) {
            this.useItemRemaining = ServerEvents.fireItemUseTick((LivingEntity) (Object) this, useItem, this.useItemRemaining);
        }
    }
}
