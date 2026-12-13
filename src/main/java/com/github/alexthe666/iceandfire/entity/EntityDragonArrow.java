package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class EntityDragonArrow extends AbstractArrow {

    public EntityDragonArrow(EntityType<? extends AbstractArrow> typeIn, Level worldIn) {
        super(typeIn, worldIn);
        this.setBaseDamage(10);
    }

    public EntityDragonArrow(EntityType<? extends AbstractArrow> typeIn, double x, double y, double z,
                             Level world) {
        // Port: arrows carry their pickup item stack (and the weapon) since 1.20.5
        super(typeIn, x, y, z, world, new ItemStack(IafItemRegistry.DRAGONBONE_ARROW.get()), null);
        this.setBaseDamage(10);
    }

    // Port: the Forge client spawn factory constructor (PlayMessages.SpawnEntity) and the NetworkHooks spawn packet
    // override are not needed on Fabric

    public EntityDragonArrow(EntityType<? extends AbstractArrow> typeIn, LivingEntity shooter, Level worldIn) {
        this(typeIn, shooter, worldIn, new ItemStack(IafItemRegistry.DRAGONBONE_ARROW.get()), null);
    }

    public EntityDragonArrow(EntityType<? extends AbstractArrow> typeIn, LivingEntity shooter, Level worldIn, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(typeIn, shooter, worldIn, pickupItemStack, firedFromWeapon);
        this.setBaseDamage(10.0F);
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput tagCompound) {
        super.addAdditionalSaveData(tagCompound);
        tagCompound.putDouble("damage", 10);
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput tagCompund) {
        super.readAdditionalSaveData(tagCompund);
        this.setBaseDamage(tagCompund.getDoubleOr("damage", 0.0D));
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(IafItemRegistry.DRAGONBONE_ARROW.get());
    }

}
