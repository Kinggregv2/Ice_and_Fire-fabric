package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.event.IafDropCapture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Port: Forge's captureDrops check in Entity#spawnAtLocation (see IafDropCapture). */
@Mixin(Entity.class)
public abstract class EntityDropCaptureMixin {

    @WrapOperation(method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean iceandfire$captureDrop(ServerLevel level, Entity entity, Operation<Boolean> original) {
        if (this instanceof IafDropCapture capture && entity instanceof ItemEntity itemEntity) {
            List<ItemEntity> drops = capture.iceandfire$getCapturedDrops();
            if (drops != null) {
                drops.add(itemEntity);
                return true;
            }
        }
        return original.call(level, entity);
    }
}
