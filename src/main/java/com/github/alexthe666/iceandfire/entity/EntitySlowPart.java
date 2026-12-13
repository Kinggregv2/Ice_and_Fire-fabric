package com.github.alexthe666.iceandfire.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class EntitySlowPart extends EntityMutlipartPart{

    public EntitySlowPart(EntityType<?> t, Level world) {
        super(t, world);
    }

    // Port: the Forge client factory constructor (PlayMessages.SpawnEntity) was removed; the client uses the
    // EntityType factory (same result: IafEntityRegistry.SLOW_MULTIPART)

    public EntitySlowPart(EntityType<?> t, LivingEntity parent, float radius, float angleYaw, float offsetY, float sizeX,
        float sizeY, float damageMultiplier) {
        super(t, parent, radius, angleYaw, offsetY, sizeX, sizeY, damageMultiplier);
    }

    public EntitySlowPart(Entity parent, float radius, float angleYaw, float offsetY, float sizeX, float sizeY, float damageMultiplier) {
        super(IafEntityRegistry.SLOW_MULTIPART.get(), parent, radius, angleYaw, offsetY, sizeX, sizeY,
            damageMultiplier);
    }

    @Override
    protected boolean isSlowFollow(){
        return true;
    }
}
