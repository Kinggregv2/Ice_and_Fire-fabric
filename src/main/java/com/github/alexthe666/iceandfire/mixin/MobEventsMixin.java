package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Port: LivingChangeTargetEvent (Mob#setTarget) and MobSpawnEvent.FinalizeSpawn (Mob#finalizeSpawn). */
@Mixin(Mob.class)
public abstract class MobEventsMixin {

    @Inject(method = "setTarget", at = @At("HEAD"))
    private void iceandfire$onChangeTarget(@Nullable LivingEntity target, CallbackInfo ci) {
        ServerEvents.fireLivingChangeTarget((Mob) (Object) this, target);
    }

    // Forge fired the event from every vanilla caller of finalizeSpawn (ForgeEventFactory.onFinalizeSpawn)
    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void iceandfire$onFinalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        ServerEvents.fireFinalizeSpawn((Mob) (Object) this);
    }
}
