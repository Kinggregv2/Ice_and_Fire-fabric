package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.NotNull;

public class EntityDeathWormEgg extends ThrowableItemProjectile {

    private boolean giant;

    public EntityDeathWormEgg(EntityType<? extends ThrowableItemProjectile> type, Level worldIn) {
        super(type, worldIn);
    }

    public EntityDeathWormEgg(EntityType<? extends ThrowableItemProjectile> type, LivingEntity throwerIn, Level worldIn,
                              boolean giant) {
        // Port: ThrowableItemProjectile constructors take the item stack now; it is set again once giant is known
        super(type, throwerIn, worldIn, ItemStack.EMPTY);
        this.giant = giant;
        this.setItem(new ItemStack(this.getDefaultItem()));
    }

    public EntityDeathWormEgg(EntityType<? extends ThrowableItemProjectile> type, double x, double y, double z,
                              Level worldIn, boolean giant) {
        super(type, x, y, z, worldIn, ItemStack.EMPTY);
        this.giant = giant;
        this.setItem(new ItemStack(this.getDefaultItem()));
    }

    // Port: NetworkHooks.getEntitySpawningPacket removed, the vanilla add entity packet is used

    // Port: IEntityAdditionalSpawnData (writeSpawnData/readSpawnData of 'giant') has no Fabric equivalent. The client
    // only used 'giant' to pick the rendered item (getDefaultItem), which is now synced through the item stack
    // entity data set in the constructors above.

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(this.getItem())), this.getX(), this.getY(), this.getZ(), (this.random.nextFloat() - 0.5D) * 0.08D, (this.random.nextFloat() - 0.5D) * 0.08D, (this.random.nextFloat() - 0.5D) * 0.08D);
            }
        }
    }

    /**
     * Called when this EntityThrowable hits a block or entity.
     */
    @Override
    protected void onHit(HitResult result) {
        Entity thrower = getOwner();
        if (result.getType() == HitResult.Type.ENTITY) {
            ((EntityHitResult) result).getEntity().hurtOrSimulate(level().damageSources().thrown(this, thrower), 0.0F);
        }

        if (!this.level().isClientSide()) {
            float wormSize = 0.25F + (float) (Math.random() * 0.35F);

            EntityDeathWorm deathworm = new EntityDeathWorm(IafEntityRegistry.DEATH_WORM.get(), this.level());
            deathworm.setVariant(random.nextInt(3));
            deathworm.setTame(true, true);
            deathworm.setWormHome(blockPosition());
            deathworm.setWormAge(1);
            deathworm.setDeathWormScale(giant ? (wormSize * 4) : wormSize);
            deathworm.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            if (thrower instanceof Player) {
                deathworm.setOwnerReference(EntityReference.of(thrower.getUUID()));
            }
            this.level().addFreshEntity(deathworm);

            this.level().broadcastEntityEvent(this, (byte) 3);
            this.remove(RemovalReason.DISCARDED);
        }
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return giant ? IafItemRegistry.DEATHWORM_EGG_GIGANTIC.get() : IafItemRegistry.DEATHWORM_EGG.get();
    }
}
