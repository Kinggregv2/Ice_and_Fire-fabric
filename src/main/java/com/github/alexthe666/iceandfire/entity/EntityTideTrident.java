package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.mixin.AbstractArrowAccessor;
import com.github.alexthe666.iceandfire.mixin.ThrownTridentAccessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

public class EntityTideTrident extends ThrownTrident {

    private static final int ADDITIONALPIERCING = 2;
    private int entitiesHit = 0;

    public EntityTideTrident(EntityType<? extends ThrownTrident> type, Level worldIn) {
        super(type, worldIn);
        // Port: ThrownTrident#tridentItem is now AbstractArrow's pickup item stack
        this.setPickupItemStack(new ItemStack(IafItemRegistry.TIDE_TRIDENT.get()));
    }

    public EntityTideTrident(Level worldIn, LivingEntity thrower, ItemStack thrownStackIn) {
        this(IafEntityRegistry.TIDE_TRIDENT.get(), worldIn);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1F, thrower.getZ());
        this.setOwner(thrower);
        this.setPickupItemStack(thrownStackIn);
        // Port: loyalty is an enchantment effect now (same value as ThrownTrident#getLoyaltyFromItem)
        this.entityData.set(ThrownTridentAccessor.iceandfire$getIdLoyalty(), this.level() instanceof ServerLevel serverLevel
            ? (byte) Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, thrownStackIn, this), 0, 127)
            : (byte) 0);
        this.entityData.set(ThrownTridentAccessor.iceandfire$getIdFoil(), thrownStackIn.hasFoil());
        int piercingLevel = EnchantmentHelper.getItemEnchantmentLevel(worldIn.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PIERCING), thrownStackIn);
        ((AbstractArrowAccessor) this).iceandfire$setPierceLevel((byte) piercingLevel);
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(IafItemRegistry.TIDE_TRIDENT.get());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity entity = result.getEntity();
        float f = 12.0F;
        Entity entity1 = this.getOwner();
        DamageSource damagesource = level().damageSources().trident(this, entity1 == null ? this : entity1);
        // Port: was f += EnchantmentHelper.getDamageBonus(this.tridentItem, livingentity.getMobType()) for living targets;
        // enchantment damage bonuses are data driven now
        if (this.level() instanceof ServerLevel serverLevel) {
            f = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, damagesource, f);
        }
        entitiesHit++;
        if (entitiesHit >= getMaxPiercing())
            ((ThrownTridentAccessor) this).iceandfire$setDealtDamage(true);
        SoundEvent soundevent = SoundEvents.TRIDENT_HIT;
        if (entity.hurtOrSimulate(damagesource, f)) {
            if (entity.getType() == EntityTypes.ENDERMAN) {
                return;
            }

            if (entity instanceof LivingEntity) {
                LivingEntity livingentity1 = (LivingEntity) entity;
                if (entity1 instanceof LivingEntity && this.level() instanceof ServerLevel serverLevel) {
                    // Port: replaces EnchantmentHelper.doPostHurtEffects / doPostDamageEffects. Channeling is an
                    // enchantment post attack effect now (lightning + trident thunder sound), which replaces the old
                    // manual block:
                    // if (this.level() instanceof ServerLevel && this.level().isThundering() && EnchantmentHelper.hasChanneling(this.tridentItem)) {
                    //     BlockPos blockpos = entity.blockPosition();
                    //     if (this.level().canSeeSky(blockpos)) {
                    //         LightningBolt lightningboltentity = EntityType.LIGHTNING_BOLT.create(this.level());
                    //         lightningboltentity.moveTo(Vec3.atCenterOf(blockpos));
                    //         lightningboltentity.setCause(entity1 instanceof ServerPlayer ? (ServerPlayer) entity1 : null);
                    //         this.level().addFreshEntity(lightningboltentity);
                    //         soundevent = SoundEvents.TRIDENT_THUNDER;
                    //         f1 = 5.0F;
                    //     }
                    // }
                    EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(serverLevel, livingentity1, damagesource, this.getWeaponItem(), weapon -> this.kill(serverLevel));
                }

                this.doPostHurtEffects(livingentity1);
            }
        }

        float f1 = 1.0F;
        this.playSound(soundevent, f1, 1.0F);
    }

    private int getMaxPiercing() {
        return ADDITIONALPIERCING + getPierceLevel();
    }

}
