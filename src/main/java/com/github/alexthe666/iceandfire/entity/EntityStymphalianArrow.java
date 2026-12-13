package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class EntityStymphalianArrow extends AbstractArrow {

    public EntityStymphalianArrow(EntityType<? extends AbstractArrow> t, Level worldIn) {
        super(t, worldIn);
        this.setBaseDamage(3.5F);
    }

    public EntityStymphalianArrow(EntityType<? extends AbstractArrow> t, Level worldIn, double x, double y,
                                  double z) {
        this(t, worldIn);
        this.setPos(x, y, z);
        this.setBaseDamage(3.5F);
    }

    // Port: the Forge client factory constructor (PlayMessages.SpawnEntity) was removed; the EntityType factory is used

    // Port: NetworkHooks.getEntitySpawningPacket removed, the vanilla add entity packet is used

    public EntityStymphalianArrow(EntityType t, Level worldIn, LivingEntity shooter) {
        this(t, worldIn, shooter, new ItemStack(IafItemRegistry.STYMPHALIAN_ARROW.get()), null);
    }

    // Port: AbstractArrow constructors take the pickup stack and the weapon it was fired from
    public EntityStymphalianArrow(EntityType t, Level worldIn, LivingEntity shooter, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(t, shooter, worldIn, pickupItemStack, firedFromWeapon);
        this.setBaseDamage(3.5F);
    }

    @Override
    public void tick() {
        super.tick();
        float sqrt = Mth.sqrt((float) (this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z));
        if (sqrt < 0.1F) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.01F, 0));
        }
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    // Port: AbstractArrow now keeps a pickup stack initialised from getDefaultPickupItem()
    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(IafItemRegistry.STYMPHALIAN_ARROW.get());
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(IafItemRegistry.STYMPHALIAN_ARROW.get());
    }
}
