package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.enums.EnumParticles;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.github.alexthe666.iceandfire.mixin.AbstractArrowBaseDamageAccessor;
import net.minecraft.core.component.DataComponents;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class EntityHydraArrow extends AbstractArrow {

    public EntityHydraArrow(EntityType<? extends AbstractArrow> t, Level worldIn) {
        super(t, worldIn);
        this.setBaseDamage(5F);
    }

    public EntityHydraArrow(EntityType<? extends AbstractArrow> t, Level worldIn, double x, double y, double z) {
        this(t, worldIn);
        this.setPos(x, y, z);
        this.setBaseDamage(5F);
    }

    // Port: the Forge custom client factory constructor (PlayMessages.SpawnEntity) is not needed on Fabric
    // public EntityHydraArrow(PlayMessages.SpawnEntity spawnEntity, Level worldIn) {
    //     this(IafEntityRegistry.HYDRA_ARROW.get(), worldIn);
    // }

    // Port: NetworkHooks.getEntitySpawningPacket is not needed on Fabric (vanilla spawn packet)

    public EntityHydraArrow(EntityType t, Level worldIn, LivingEntity shooter) {
        // Port: arrows now carry their pickup item stack and the weapon they were fired from
        this(t, worldIn, shooter, new ItemStack(IafItemRegistry.HYDRA_ARROW.get()), null);
    }

    public EntityHydraArrow(EntityType t, Level worldIn, LivingEntity shooter, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(t, shooter, worldIn, pickupItemStack, firedFromWeapon);
        this.setBaseDamage(5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && !this.isInGround()) {
            double d0 = this.random.nextGaussian() * 0.02D;
            double d1 = this.random.nextGaussian() * 0.02D;
            double d2 = this.random.nextGaussian() * 0.02D;
            double d3 = 10.0D;
            double xRatio = this.getDeltaMovement().x * this.getBbHeight();
            double zRatio = this.getDeltaMovement().z * this.getBbHeight();
            IceAndFire.PROXY.spawnParticle(EnumParticles.Hydra, this.getX() + xRatio + (double) (this.random.nextFloat() * this.getBbWidth() * 1.0F) - (double) this.getBbWidth() - d0 * 10.0D, this.getY() + (double) (this.random.nextFloat() * this.getBbHeight()) - d1 * 10.0D, this.getZ() + zRatio + (double) (this.random.nextFloat() * this.getBbWidth() * 1.0F) - (double) this.getBbWidth() - d2 * 10.0D, 0.1D, 1.0D, 0.1D);
            IceAndFire.PROXY.spawnParticle(EnumParticles.Hydra, this.getX() + xRatio + (double) (this.random.nextFloat() * this.getBbWidth() * 1.0F) - (double) this.getBbWidth() - d0 * 10.0D, this.getY() + (double) (this.random.nextFloat() * this.getBbHeight()) - d1 * 10.0D, this.getZ() + zRatio + (double) (this.random.nextFloat() * this.getBbWidth() * 1.0F) - (double) this.getBbWidth() - d2 * 10.0D, 0.1D, 1.0D, 0.1D);
        }
    }

    protected void damageShield(Player player, float damage) {
        // Port: Forge ToolActions.SHIELD_BLOCK -> items with the blocks_attacks component (shields)
        if (damage >= 3.0F && player.getUseItem().has(DataComponents.BLOCKS_ATTACKS)) {
            ItemStack copyBeforeUse = player.getUseItem().copy();
            int i = 1 + Mth.floor(damage);
            // Port: the break callback (broadcastBreakEvent(CHEST)) is done by hurtAndBreak(amount, entity, slot)
            player.getUseItem().hurtAndBreak(i, player, EquipmentSlot.CHEST);

            if (player.getUseItem().isEmpty()) {
                InteractionHand Hand = player.getUsedItemHand();
                // Port: ForgeEventFactory.onPlayerDestroyItem (Forge-only event) has no Fabric equivalent
                // net.minecraftforge.event.ForgeEventFactory.onPlayerDestroyItem(player, copyBeforeUse, Hand);

                // Port: Entity#setItemSlot (a no-op for projectiles in 1.20.1) no longer exists on Entity
                // if (Hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
                //     this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                // } else {
                //     this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                // }
                player.stopUsingItem();
                this.playSound(SoundEvents.SHIELD_BREAK.value(), 0.8F, 0.8F + this.level().getRandom().nextFloat() * 0.4F);
            }
        }
    }

    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity living) {
        if (living instanceof Player) {
            this.damageShield((Player) living, (float) ((AbstractArrowBaseDamageAccessor) this).iceandfire$getBaseDamage());
        }
        living.addEffect(new MobEffectInstance(MobEffects.POISON, 300, 0));
        Entity shootingEntity = this.getOwner();
        if (shootingEntity instanceof LivingEntity) {
            ((LivingEntity) shootingEntity).heal((float) ((AbstractArrowBaseDamageAccessor) this).iceandfire$getBaseDamage());
        }
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(IafItemRegistry.HYDRA_ARROW.get());
    }

    // Port: new abstract method in 26.3
    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(IafItemRegistry.HYDRA_ARROW.get());
    }
}
