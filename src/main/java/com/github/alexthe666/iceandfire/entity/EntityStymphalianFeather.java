package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;

public class EntityStymphalianFeather extends AbstractArrow {

    public EntityStymphalianFeather(EntityType<? extends AbstractArrow> t, Level worldIn) {
        super(t, worldIn);
    }

    public EntityStymphalianFeather(EntityType<? extends AbstractArrow> t, Level worldIn, LivingEntity shooter) {
        // Port: AbstractArrow constructors take the pickup stack and the weapon it was fired from
        super(t, shooter, worldIn, new ItemStack(IafItemRegistry.STYMPHALIAN_BIRD_FEATHER.get()), null);
        this.setBaseDamage(IafConfig.stymphalianBirdFeatherAttackStength);
    }

    // Port: the Forge client factory constructor (PlayMessages.SpawnEntity) was removed; the EntityType factory is used

    // Port: NetworkHooks.getEntitySpawningPacket removed, the vanilla add entity packet is used

    @Override
    public void remove(@NotNull RemovalReason reason) {
        super.remove(reason);
        if (IafConfig.stymphalianBirdFeatherDropChance > 0) {
            if (this.level().isClientSide() && this.random.nextInt(IafConfig.stymphalianBirdFeatherDropChance) == 0) {
                // Port: spawnAtLocation needs a ServerLevel now; in 1.20.1 it already did nothing on the client
                if (this.level() instanceof ServerLevel serverLevel) {
                    this.spawnAtLocation(serverLevel, getPickupItem(), 0.1F);
                }
            }
        }

    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 100) {
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult entityHit) {
        Entity shootingEntity = this.getOwner();
        if (shootingEntity instanceof EntityStymphalianBird && entityHit.getEntity() != null && entityHit.getEntity() instanceof EntityStymphalianBird) {
            return;
        } else {
            super.onHitEntity(entityHit);
            if (entityHit.getEntity() != null && entityHit.getEntity() instanceof EntityStymphalianBird) {
                LivingEntity LivingEntity = (LivingEntity) entityHit.getEntity();
                LivingEntity.setArrowCount(LivingEntity.getArrowCount() - 1);
                ItemStack itemstack1 = LivingEntity.isUsingItem() ? LivingEntity.getUseItem() : ItemStack.EMPTY;
                // Port: ToolActions.SHIELD_BLOCK -> items that block attacks have the BLOCKS_ATTACKS component
                if (itemstack1.has(DataComponents.BLOCKS_ATTACKS)) {
                    damageShield(LivingEntity, 1.0F);
                }
            }

        }
    }

    protected void damageShield(LivingEntity entity, float damage) {
        if (damage >= 3.0F && entity.getUseItem().has(DataComponents.BLOCKS_ATTACKS)) {
            ItemStack copyBeforeUse = entity.getUseItem().copy();
            int i = 1 + Mth.floor(damage);
            InteractionHand Hand = entity.getUsedItemHand();
            // Port: the break callback (broadcastBreakEvent) is handled by hurtAndBreak(int, LivingEntity, InteractionHand)
            copyBeforeUse.hurtAndBreak(i, entity, Hand);
            if (entity.getUseItem().isEmpty()) {
                // Port: Forge's ForgeEventFactory.onPlayerDestroyItem event has no Fabric equivalent
                // Port: Entity#setItemSlot (a no-op for non-living entities in 1.20.1) no longer exists on the
                // arrow; the original calls were:
                // if (Hand == InteractionHand.MAIN_HAND) this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                // else this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                this.playSound(SoundEvents.SHIELD_BREAK.value(), 0.8F, 0.8F + this.level().getRandom().nextFloat() * 0.4F);
            }
        }
    }

    // Port: AbstractArrow now keeps a pickup stack initialised from getDefaultPickupItem()
    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(IafItemRegistry.STYMPHALIAN_BIRD_FEATHER.get());
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(IafItemRegistry.STYMPHALIAN_BIRD_FEATHER.get());
    }
}
