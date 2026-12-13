package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Port: ProjectileImpactEvent. A canceled impact skips onHit, like Forge's onProjectileImpact checks. */
@Mixin(Projectile.class)
public abstract class ProjectileEventsMixin {

    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onProjectileImpact(HitResult hitResult, CallbackInfoReturnable<ProjectileDeflection> cir) {
        if (ServerEvents.fireProjectileImpact((Projectile) (Object) this, hitResult)) {
            cir.setReturnValue(ProjectileDeflection.NONE);
        }
    }
}
