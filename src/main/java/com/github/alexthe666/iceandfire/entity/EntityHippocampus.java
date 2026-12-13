package com.github.alexthe666.iceandfire.entity;

import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.github.alexthe666.iceandfire.citadel.animation.Animation;
import com.github.alexthe666.iceandfire.citadel.animation.AnimationHandler;
import com.github.alexthe666.iceandfire.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.datagen.tags.IafItemTags;
import com.github.alexthe666.iceandfire.entity.ai.AquaticAIFindWaterTarget;
import com.github.alexthe666.iceandfire.entity.ai.AquaticAIGetInWater;
import com.github.alexthe666.iceandfire.entity.ai.HippocampusAIWander;
import com.github.alexthe666.iceandfire.entity.util.ChainBuffer;
import com.github.alexthe666.iceandfire.entity.util.ICustomMoveController;
import com.github.alexthe666.iceandfire.entity.util.ISyncMount;
import com.github.alexthe666.iceandfire.inventory.HippocampusContainerMenu;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;

// Port: net.minecraft.world.ContainerListener and Saddleable no longer exist; containerChanged is called by
// ListenedContainer and the saddle methods are kept (used by the SaddleItem logic in mobInteract)
public class EntityHippocampus extends TamableAnimal implements ISyncMount, IAnimatedEntity, ICustomMoveController {

    public static final int INV_SLOT_SADDLE = 0;
    public static final int INV_SLOT_CHEST = 1;
    public static final int INV_SLOT_ARMOR = 2;
    public static final int INV_BASE_COUNT = 3;
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(EntityHippocampus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SADDLE = SynchedEntityData.defineId(EntityHippocampus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARMOR = SynchedEntityData.defineId(EntityHippocampus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(EntityHippocampus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> CONTROL_STATE = SynchedEntityData.defineId(EntityHippocampus.class, EntityDataSerializers.BYTE);
    // These are from TamableAnimal
    private static final int FLAG_SITTING = 1;
    private static final int FLAG_TAME = 4;
    private static final Component CONTAINER_TITLE = Component.translatable("entity.iceandfire.hippocampus");

    public static Animation ANIMATION_SPEAK;
    public float onLandProgress;

    public ChainBuffer tail_buffer;

    public SimpleContainer inventory;
    public float sitProgress;
    private int animationTick;
    private Animation currentAnimation;
    // Port: the Forge item handler capability (LazyOptional<InvWrapper> itemHandler) has no Fabric equivalent for entities

    public EntityHippocampus(EntityType<? extends EntityHippocampus> entityType, Level worldIn) {
        super(entityType, worldIn);
        ANIMATION_SPEAK = Animation.create(15);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new EntityHippocampus.HippoMoveControl(this);
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1F); // Port: setMaxUpStep -> step height attribute
        if (worldIn.isClientSide()) {
            tail_buffer = new ChainBuffer();
        }
        this.createInventory();
    }

    public static int getIntFromArmor(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() == Items.IRON_HORSE_ARMOR) {
            return 1;
        }
        if (!stack.isEmpty() && stack.getItem() == Items.GOLDEN_HORSE_ARMOR) {
            return 2;
        }
        if (!stack.isEmpty() && stack.getItem() == Items.DIAMOND_HORSE_ARMOR) {
            return 3;
        }
        return 0;
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    public static AttributeSupplier.Builder bakeAttributes() {
        return Mob.createMobAttributes()
                // Port: 26.3 TemptGoal reads its range from this attribute (it was a fixed 10 blocks in 1.20.1)
                .add(Attributes.TEMPT_RANGE, 10.0D)
                //HEALTH
                .add(Attributes.MAX_HEALTH, 40.0D)
                //SPEED
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                //ATTACK
                .add(Attributes.ATTACK_DAMAGE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new AquaticAIFindWaterTarget(this, 10, true));
        this.goalSelector.addGoal(2, new AquaticAIGetInWater(this, 1.0D));
        this.goalSelector.addGoal(3, new HippocampusAIWander(this, 1));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));

        this.addBehaviourGoals();
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(0, new TemptGoal(this, 1.0D, stack -> stack.is(IafItemTags.TEMPT_HIPPOCAMPUS), false));
    }

    @Override
    protected int getBaseExperienceReward(@NotNull ServerLevel level) {
        return 2;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos) {
        return this.level().getBlockState(pos.below()).is(Blocks.WATER) ? 10.0F : this.level().getMaxLocalRawBrightness(pos) - 0.5F;
    }

    // Port: MobType was removed. MobType.WATER made the hippocampus breathe under water (canBreatheUnderwater below)
    // and sensitive to Impaling (entity type tag minecraft:aquatic, see the data tags)
    // public @NotNull MobType getMobType() { return MobType.WATER; }

    // Port: Forge's isPushedByFluid(FluidType) delegated to this vanilla method
    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected boolean considersEntityAsAlly(@NotNull Entity entityIn) {
        if (this.isTame()) {
            LivingEntity livingentity = this.getOwner();
            if (entityIn == livingentity) {
                return true;
            }
            if (entityIn instanceof TamableAnimal) {
                return ((TamableAnimal) entityIn).isOwnedBy(livingentity);
            }
            if (livingentity != null) {
                return livingentity.isAlliedTo(entityIn);
            }
        }

        return super.considersEntityAsAlly(entityIn);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
        builder.define(ARMOR, 0);
        builder.define(SADDLE, Boolean.FALSE);
        builder.define(CHESTED, Boolean.FALSE);
        builder.define(CONTROL_STATE, (byte) 0);
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        Entity entity = this.getFirstPassenger();
        if (entity instanceof Mob) {
            return (Mob) entity;
        } else {
            if (this.isSaddled()) {
                entity = this.getFirstPassenger();
                if (entity instanceof Player) {
                    return (Player) entity;
                }
            }

            return null;
        }
    }

    @Override
    public @NotNull ItemStack equipItemIfPossible(@NotNull ServerLevel level, @Nullable ItemStack itemStackIn) {
        if (itemStackIn == null)
            return ItemStack.EMPTY;
        EquipmentSlot equipmentSlot = getEquipmentSlotForItem(itemStackIn);
        int j = equipmentSlot.getIndex() - 500 + 2;
        if (j >= 0 && j < this.inventory.getContainerSize()) {
            this.inventory.setItem(j, itemStackIn);
            return itemStackIn;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    protected void dropEquipment(@NotNull ServerLevel level) {
        super.dropEquipment(level);
        if (inventory != null && !this.level().isClientSide()) {
            for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
                ItemStack itemstack = this.inventory.getItem(i);
                // Port: hasVanishingCurse -> PREVENT_EQUIPMENT_DROP enchantment effect
                if (!itemstack.isEmpty() && !EnchantmentHelper.has(itemstack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                    this.spawnAtLocation(level, itemstack);
                }
            }
        }
        if (this.isChested()) {
            if (!this.level().isClientSide()) {
                this.spawnAtLocation(level, Blocks.CHEST);
            }
            this.setChested(false);
        }
    }

    protected void dropChestItems() {
        for (int i = 3; i < 18; i++) {
            if (!inventory.getItem(i).isEmpty()) {
                if (!level().isClientSide()) {
                    this.spawnAtLocation((ServerLevel) this.level(), inventory.getItem(i), 1);
                }
                inventory.removeItemNoUpdate(i);
            }
        }
    }

    private void updateControlState(int i, boolean newState) {
        byte prevState = entityData.get(CONTROL_STATE);
        if (newState) {
            entityData.set(CONTROL_STATE, (byte) (prevState | (1 << i)));
        } else {
            entityData.set(CONTROL_STATE, (byte) (prevState & ~(1 << i)));
        }
    }

    @Override
    public byte getControlState() {
        return entityData.get(CONTROL_STATE);
    }

    @Override
    public void setControlState(byte state) {
        entityData.set(CONTROL_STATE, state);
    }

    @Override
    public boolean canRide(@NotNull Entity rider) {
        return true;
    }

    @Override
    public void positionRider(@NotNull Entity passenger, @NotNull MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (this.hasPassenger(passenger)) {
            yBodyRot = getYRot();
            this.setYBodyRot(passenger.getYRot());
        }
        double ymod1 = this.onLandProgress * -0.02;
        passenger.setPos(this.getX(), this.getY() + 0.6F + ymod1, this.getZ());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.random.nextInt(900) == 0 && this.deathTime == 0) {
                this.heal(1.0F);
            }
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
        if (getControllingPassenger() != null && this.tickCount % 20 == 0) {
            (getControllingPassenger()).addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 30, 0, true, false));
        }

        if (level().isClientSide()) {
            tail_buffer.calculateChainSwingBuffer(40, 10, 1F, this);
        }
        boolean inWater = this.isInWater();
        if (!inWater && onLandProgress < 20.0F) {
            onLandProgress += 1F;
        } else if (inWater && onLandProgress > 0.0F) {
            onLandProgress -= 1F;
        }
        boolean sitting = isOrderedToSit();
        if (sitting && sitProgress < 20.0F) {
            sitProgress += 0.5F;
        } else if (!sitting && sitProgress > 0.0F) {
            sitProgress -= 0.5F;
        }
    }

    @Override
    protected void tickRidden(@NotNull Player player, @NotNull Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        Vec2 vec2 = this.getRiddenRotation(player);
        this.setRot(vec2.y, vec2.x);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        if (this.isLocalInstanceAuthoritative()) { // Port: isControlledByLocalInstance
            Vec3 vec3 = this.getDeltaMovement();

            if (this.isGoingUp()) {
                if (!this.isInWater() && this.onGround()) {
                    this.jumpFromGround();
                    // Port: ForgeHooks.onLivingJump (Forge LivingJumpEvent) has no Fabric equivalent
                } else if (this.isInWater()) {
                    this.setDeltaMovement(vec3.add(0, 0.04F, 0));
                }
            }
            if (this.isGoingDown() && this.isInWater()) {
                this.setDeltaMovement(vec3.add(0, -0.025F, 0));
            }
        }
    }

    protected @NotNull Vec3 getRiddenInput(Player player, @NotNull Vec3 travelVector) {
        float f = player.xxa * 0.5F;
        float f1 = player.zza;
        if (f1 <= 0.0F) {
            f1 *= 0.25F;
        }

        return new Vec3(f, 0.0D, f1);

    }

    protected Vec2 getRiddenRotation(LivingEntity entity) {
        return new Vec2(entity.getXRot() * 0.5F, entity.getYRot());
    }

    protected float getRiddenSpeed(@NotNull Player player) {
        float speed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.6F;
        if (this.isInWater())
            speed *= (float) IafConfig.hippocampusSwimSpeedMod;
        else
            speed *= 0.2F;
        return speed;
    }


    public boolean isGoingUp() {
        return (entityData.get(CONTROL_STATE) & 1) == 1;
    }

    public boolean isGoingDown() {
        return (entityData.get(CONTROL_STATE) >> 1 & 1) == 1;
    }

    public boolean isBlinking() {
        return this.tickCount % 50 > 43;
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", this.getVariant());
        compound.putBoolean("Chested", this.isChested());
        compound.putBoolean("Saddled", this.isSaddled());
        compound.putInt("Armor", this.getArmor());
        // Port: same "Items" list of stacks with a "Slot" byte, written through ItemStackWithSlot
        ValueOutput.TypedOutputList<ItemStackWithSlot> nbttaglist = compound.list("Items", ItemStackWithSlot.CODEC);
        for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
            ItemStack itemstack = this.inventory.getItem(i);
            if (!itemstack.isEmpty()) {
                nbttaglist.add(new ItemStackWithSlot(i, itemstack));
            }
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.setVariant(compound.getIntOr("Variant", 0));
        this.setChested(compound.getBooleanOr("Chested", false));
        this.setSaddled(compound.getBooleanOr("Saddled", false));
        this.setArmor(compound.getIntOr("Armor", 0));
        if (inventory != null) {
            ValueInput.TypedInputList<ItemStackWithSlot> nbttaglist = compound.listOrEmpty("Items", ItemStackWithSlot.CODEC);
            this.createInventory();
            for (ItemStackWithSlot CompoundNBT : nbttaglist) {
                int j = CompoundNBT.slot() & 255;
                this.inventory.setItem(j, CompoundNBT.stack());
            }
        }
    }

    protected int getInventorySize() {
        return this.isChested() ? 18 : 3;
    }

    protected void createInventory() {
        SimpleContainer simplecontainer = this.inventory;
        this.inventory = new ListenedContainer(this.getInventorySize());
        if (simplecontainer != null) {
            if (simplecontainer instanceof ListenedContainer listened) {
                listened.removeListener(this);
            }
            int i = Math.min(simplecontainer.getContainerSize(), this.inventory.getContainerSize());

            for (int j = 0; j < i; ++j) {
                ItemStack itemstack = simplecontainer.getItem(j);
                if (!itemstack.isEmpty()) {
                    this.inventory.setItem(j, itemstack.copy());
                }
            }
        }

        ((ListenedContainer) this.inventory).addListener(this);
        this.updateContainerEquipment();
    }

    protected void updateContainerEquipment() {
        if (!this.level().isClientSide()) {
            this.setSaddled(!this.inventory.getItem(INV_SLOT_SADDLE).isEmpty());
            this.setChested(!this.inventory.getItem(INV_SLOT_CHEST).isEmpty());
            this.setArmor(getIntFromArmor(this.inventory.getItem(INV_SLOT_ARMOR)));
        }
    }

    // Port: getCapability(ITEM_HANDLER) / invalidateCaps exposed the inventory to other Forge mods; no Fabric equivalent

    public boolean hasInventoryChanged(Container pInventory) {
        return this.inventory != pInventory;
    }

    // Port: was Saddleable#isSaddleable
    public boolean isSaddleable() {
        return this.isAlive() && !this.isBaby() && this.isTame();
    }

    // Port: was Saddleable#equipSaddle
    public void equipSaddle(@Nullable SoundSource pSource) {
        this.inventory.setItem(0, new ItemStack(Items.SADDLE));
    }

    @Override
    public boolean isSaddled() {
        return this.entityData.get(SADDLE);
    }

    public void setSaddled(boolean saddle) {
        this.entityData.set(SADDLE, saddle);
    }

    public boolean isChested() {
        return this.entityData.get(CHESTED);
    }

    public void setChested(boolean chested) {
        this.entityData.set(CHESTED, chested);
        if (!chested)
            dropChestItems();
    }

    public int getArmor() {
        return this.entityData.get(ARMOR);
    }

    public void setArmor(int armorType) {
        this.entityData.set(ARMOR, armorType);
        double armorValue = switch (armorType) {
            case 1 -> 10;
            case 2 -> 20;
            case 3 -> 30;
            default -> 0;
        };
        this.getAttribute(Attributes.ARMOR).setBaseValue(armorValue);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, variant);
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor worldIn, @NotNull DifficultyInstance difficultyIn, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnDataIn) {
        SpawnGroupData data = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn);
        this.setVariant(this.getRandom().nextInt(6));
        return data;
    }

    @Override
    public int getAnimationTick() {
        return animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return currentAnimation;
    }

    @Override
    public void setAnimation(Animation animation) {
        currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{IAnimatedEntity.NO_ANIMATION, ANIMATION_SPEAK};
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel serverWorld, @NotNull AgeableMob ageable) {
        if (ageable instanceof EntityHippocampus) {
            EntityHippocampus hippo = new EntityHippocampus(IafEntityRegistry.HIPPOCAMPUS.get(), this.level());
            hippo.setVariant(this.getRandom().nextBoolean() ? this.getVariant() : ((EntityHippocampus) ageable).getVariant());
            return hippo;
        }
        return null;
    }

    // Port: Forge's canDrownInFluidType(FluidType) -> false; together with MobType.WATER this meant the
    // hippocampus never drowns
    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void travel(@NotNull Vec3 pTravelVector) {
        if (this.isLocalInstanceAuthoritative() && this.isInWater()) { // Port: isControlledByLocalInstance
            this.moveRelative(0.1F, pTravelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(pTravelVector);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(IafItemTags.BREED_HIPPOCAMPUS);
    }

    @Override
    public void playAmbientSound() {
        if (this.getAnimation() == this.NO_ANIMATION) {
            this.setAnimation(ANIMATION_SPEAK);
        }
        super.playAmbientSound();
    }

    @Override
    protected void playHurtSound(@NotNull DamageSource source) {
        if (this.getAnimation() == this.NO_ANIMATION) {
            this.setAnimation(ANIMATION_SPEAK);
        }
        super.playHurtSound(source);
    }

    @Override
    public @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        // Breed item
        if (itemstack.is(IafItemTags.BREED_HIPPOCAMPUS) && this.getAge() == 0 && !isInLove()) {
            this.setOrderedToSit(false);
            this.setInLove(player);
            this.playSound(SoundEvents.GENERIC_EAT.value(), 1, 1);
            if (!player.isCreative()) {
                itemstack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        // Food item
        if (itemstack.is(IafItemTags.HEAL_HIPPOCAMPUS)) {
            if (!level().isClientSide()) {
                this.heal(5);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 1, 1);
                for (int i = 0; i < 3; i++) {
                    this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(itemstack)), this.getX() + this.random.nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(), this.getY() + this.random.nextFloat() * this.getBbHeight(), this.getZ() + this.random.nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(), 0, 0, 0);
                }
                if (!player.isCreative()) {
                    itemstack.shrink(1);
                }
            }
            if (!this.isTame() && this.getRandom().nextInt(3) == 0) {
                this.tame(player);
                for (int i = 0; i < 6; i++) {
                    this.level().addParticle(ParticleTypes.HEART, this.getX() + this.random.nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(), this.getY() + this.random.nextFloat() * this.getBbHeight(), this.getZ() + this.random.nextFloat() * this.getBbWidth() * 2.0F - this.getBbWidth(), 0, 0, 0);
                }
            }
            return InteractionResult.SUCCESS;

        }
        // Owner
        if (isOwnedBy(player) && itemstack.getItem() == Items.STICK) {
            this.setOrderedToSit(!this.isOrderedToSit());
            return InteractionResult.SUCCESS;
        }
        // Inventory
        if (isOwnedBy(player) && itemstack.isEmpty() && player.isShiftKeyDown()) {
            this.openInventory(player);
            return this.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME; // Port: sidedSuccess
        }
        // Riding
        if (isOwnedBy(player) && this.isSaddled() && !this.isBaby() && !player.isPassenger()) {
            doPlayerRide(player);
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = super.mobInteract(player, hand);
        // Port: the Saddleable interface is gone; 1.20.1 SaddleItem#interactLivingEntity ran when the mob interaction
        // did not consume the click
        if (!result.consumesAction() && itemstack.is(Items.SADDLE) && this.isAlive()) {
            if (!this.isSaddled() && this.isSaddleable()) {
                if (!player.level().isClientSide()) {
                    this.equipSaddle(SoundSource.NEUTRAL);
                    this.level().gameEvent(this, GameEvent.EQUIP, this.position());
                    itemstack.shrink(1);
                }
                return player.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
        }
        return result;
    }

    protected void doPlayerRide(Player pPlayer) {
        this.setOrderedToSit(false);
        if (!this.level().isClientSide()) {
            pPlayer.setYRot(this.getYRot());
            pPlayer.setXRot(this.getXRot());
            pPlayer.startRiding(this);
        }
    }

    public void openInventory(Player player) {
        if (!this.level().isClientSide())
            player.openMenu(getMenuProvider()); // Port: NetworkHooks.openScreen
        IceAndFire.PROXY.setReferencedMob(this);
    }

    public MenuProvider getMenuProvider() {
        return new SimpleMenuProvider((containerId, playerInventory, player) -> new HippocampusContainerMenu(containerId, inventory, playerInventory, this), CONTAINER_TITLE);
    }

    @Override
    public void up(boolean up) {
        updateControlState(0, up);
    }

    @Override
    public void down(boolean down) {
        updateControlState(1, down);
    }

    @Override
    public void attack(boolean attack) {
    }

    @Override
    public void strike(boolean strike) {

    }

    @Override
    public void dismount(boolean dismount) {
        updateControlState(2, dismount);
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return IafSoundRegistry.HIPPOCAMPUS_IDLE;
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(@NotNull DamageSource damageSourceIn) {
        return IafSoundRegistry.HIPPOCAMPUS_HURT;
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return IafSoundRegistry.HIPPOCAMPUS_DIE;
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Nullable
    public Player getRidingPlayer() {
        if (this.getControllingPassenger() instanceof Player player) {
            return player;
        }
        return null;
    }

    public int getInventoryColumns() {
        return 5; // TODO :: Introduce upgrade item?
    }

    // Port: was ContainerListener#containerChanged
    public void containerChanged(@NotNull Container pInvBasic) {
        boolean flag = this.isSaddled();
        this.updateContainerEquipment();
        if (this.tickCount > 20 && !flag && this.isSaddled()) {
            this.playSound(SoundEvents.HORSE_SADDLE.value(), 0.5F, 1.0F);
        }

    }

    /**
     * Port: SimpleContainer no longer has listeners; this restores the 1.20.1 behaviour of calling
     * containerChanged from setChanged().
     */
    static class ListenedContainer extends SimpleContainer {
        @Nullable
        private EntityHippocampus listener;

        ListenedContainer(int size) {
            super(size);
        }

        void addListener(EntityHippocampus listener) {
            this.listener = listener;
        }

        void removeListener(EntityHippocampus listener) {
            if (this.listener == listener) {
                this.listener = null;
            }
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (this.listener != null) {
                this.listener.containerChanged(this);
            }
        }
    }

    /**
     * Only called Server side
     */
    class HippoMoveControl extends MoveControl {
        private final EntityHippocampus hippo = EntityHippocampus.this;

        public HippoMoveControl(EntityHippocampus entityHippocampus) {
            super(entityHippocampus);
        }

        private void updateSpeed() {
            if (this.hippo.isInWater()) {
                this.hippo.setDeltaMovement(this.hippo.getDeltaMovement().add(0.0D, 0.005D, 0.0D));

            } else if (this.hippo.onGround()) {
                this.hippo.setSpeed(Math.max(this.hippo.getSpeed() / 4.0F, 0.06F));
            }
        }

        @Override
        public void tick() {
            this.updateSpeed();
            if (this.operation == MoveControl.Operation.MOVE_TO && !this.hippo.getNavigation().isDone()) {
                double d0 = this.wantedX - this.hippo.getX();
                double d1 = this.wantedY - this.hippo.getY();
                double d2 = this.wantedZ - this.hippo.getZ();
                double distance = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                if (distance < (double) 1.0E-5F) {
                    this.mob.setSpeed(0.0F);
                } else {
                    d1 /= distance;
                    float minRotation = (float) (Mth.atan2(d2, d0) * (double) (180F / (float) Math.PI)) - 90.0F;
                    this.hippo.setYRot(this.rotlerp(this.hippo.getYRot(), minRotation, 90.0F));
                    this.hippo.yBodyRot = this.hippo.getYRot();
                    float maxSpeed = (float) (this.speedModifier * this.hippo.getAttributeValue(Attributes.MOVEMENT_SPEED));
                    maxSpeed *= 0.6F;
                    if (this.hippo.isInWater()) {
                        maxSpeed *= (float) IafConfig.hippocampusSwimSpeedMod;
                    } else {
                        maxSpeed *= 0.2F;
                    }
                    this.hippo.setSpeed(Mth.lerp(0.125F, this.hippo.getSpeed(), maxSpeed));
                    this.hippo.setDeltaMovement(this.hippo.getDeltaMovement().add(0.0D, (double) this.hippo.getSpeed() * d1 * 0.1D, 0.0D));
                }
            } else {
                this.hippo.setSpeed(0.0F);
            }
        }
    }

}
