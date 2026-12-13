package com.github.alexthe666.iceandfire.event;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.datagen.tags.IafItemTags;
import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.entity.ai.AiDebug;
import com.github.alexthe666.iceandfire.entity.ai.EntitySheepAIFollowCyclops;
import com.github.alexthe666.iceandfire.entity.ai.VillagerAIFearUntamed;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import com.github.alexthe666.iceandfire.entity.util.IAnimalFear;
import com.github.alexthe666.iceandfire.entity.util.IVillagerFear;
import com.github.alexthe666.iceandfire.item.*;
import com.github.alexthe666.iceandfire.message.MessagePlayerHitMultipart;
import com.github.alexthe666.iceandfire.message.MessageSwingArm;
import com.github.alexthe666.iceandfire.message.MessageSyncPath;
import com.github.alexthe666.iceandfire.misc.IafDamageRegistry;
import com.github.alexthe666.iceandfire.misc.IafTagRegistry;
import com.github.alexthe666.iceandfire.pathfinding.raycoms.Pathfinding;
import com.github.alexthe666.iceandfire.pathfinding.raycoms.pathjobs.AbstractPathJob;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import com.github.alexthe666.iceandfire.compat.forge.Cancelable;
import com.github.alexthe666.iceandfire.compat.forge.Event;
import com.github.alexthe666.iceandfire.compat.forge.ItemNbt;
import org.jspecify.annotations.Nullable;
import com.github.alexthe666.iceandfire.mixin.CombatTrackerAccessor;
import com.github.alexthe666.iceandfire.mixin.MobGoalSelectorAccessor;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Port: the Forge {@code @SubscribeEvent} listeners are kept 1:1. {@link #register()} hooks them to Fabric API events;
 * events Fabric does not have are fired from mixins in {@code com.github.alexthe666.iceandfire.mixin} through the
 * static {@code fire...} methods at the bottom of this class. The small nested event classes mirror the Forge events
 * so the listener bodies stay unchanged.
 */
public class ServerEvents {

    // Port: the original registered one instance with MinecraftForge.EVENT_BUS.register(new ServerEvents()) and the
    // static listeners through @Mod.EventBusSubscriber
    private static final ServerEvents INSTANCE = new ServerEvents();

    public static void register() {
        // ServerAboutToStartEvent
        ServerLifecycleEvents.SERVER_STARTING.register(server -> addNewVillageBuilding(new ServerAboutToStartEvent(server)));
        // PlayerInteractEvent.RightClickItem (fired on both sides, never canceled by Ice and Fire)
        UseItemCallback.EVENT.register((player, level, hand) -> {
            INSTANCE.onEntityUseItem(new PlayerInteractEvent.RightClickItem(player, level, hand));
            return InteractionResult.PASS;
        });
        // PlayerInteractEvent.EntityInteract
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(player, level, hand, entity);
            INSTANCE.onEntityInteract(event);
            return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
        });
        // PlayerInteractEvent.RightClickBlock (fired on both sides, never canceled by Ice and Fire)
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            INSTANCE.onPlayerRightClick(new PlayerInteractEvent.RightClickBlock(player, level, hand, hitResult));
            return InteractionResult.PASS;
        });
        // BlockEvent.BreakEvent (never canceled by Ice and Fire)
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            INSTANCE.onBreakBlock(new BlockEvent.BreakEvent(level, pos, state, player));
            return true;
        });
        // PlayerEvent.PlayerLoggedOutEvent
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> INSTANCE.onPlayerLeaveEvent(new PlayerEvent.PlayerLoggedOutEvent(handler.player)));
        // VillagerTradesEvent
        // TODO(port): villager trades are data driven in 26.3 (villager_trade / trade_set registries) and there is no
        //  event to add listings in code. The scribe trades from IafVillagerRegistry.addScribeTrades have to be provided
        //  as data for the scribe profession. Original listener kept below (onVillagerTrades).
    }


    public static final UUID ALEX_UUID = UUID.fromString("71363abe-fd03-49c9-940d-aae8b8209b7c");
    // FIXME :: No check for shouldFear()?
    private static final Predicate<LivingEntity> VILLAGER_FEAR = entity -> entity instanceof IVillagerFear;
    private final Random rand = new Random();

    private static void signalChickenAlarm(LivingEntity chicken, LivingEntity attacker) {
        final float d0 = IafConfig.cockatriceChickenSearchLength;
        final List<EntityCockatrice> list = chicken.level().getEntitiesOfClass(EntityCockatrice.class, (new AABB(chicken.getX(), chicken.getY(), chicken.getZ(), chicken.getX() + 1.0D, chicken.getY() + 1.0D, chicken.getZ() + 1.0D)).inflate(d0, 10.0D, d0));
        if (list.isEmpty()) return;

        for (final EntityCockatrice cockatrice : list) {
            if (!(attacker instanceof EntityCockatrice)) {
                if (!DragonUtils.hasSameOwner(cockatrice, attacker)) {
                    if (attacker instanceof Player player) {
                        if (!player.isCreative() && !cockatrice.isOwnedBy(player)) {
                            cockatrice.setTarget(player);
                        }
                    } else {
                        cockatrice.setTarget(attacker);
                    }
                }
            }
        }
    }

    private static void signalAmphithereAlarm(LivingEntity villager, LivingEntity attacker) {
        final float d0 = IafConfig.amphithereVillagerSearchLength;
        final List<EntityAmphithere> list = villager.level().getEntitiesOfClass(EntityAmphithere.class, (new AABB(villager.getX() - 1.0D, villager.getY() - 1.0D, villager.getZ() - 1.0D, villager.getX() + 1.0D, villager.getY() + 1.0D, villager.getZ() + 1.0D)).inflate(d0, d0, d0));
        if (list.isEmpty()) return;

        for (final Entity entity : list) {
            if (entity instanceof EntityAmphithere amphithere && !(attacker instanceof EntityAmphithere)) {
                if (!DragonUtils.hasSameOwner(amphithere, attacker)) {
                    if (attacker instanceof Player player) {
                        if (!player.isCreative() && !amphithere.isOwnedBy(player)) {
                            amphithere.setTarget(player);
                        }
                    } else {
                        amphithere.setTarget(attacker);
                    }
                }
            }
        }
    }

    private static boolean isInEntityTag(Identifier loc, EntityType<?> type) {
        return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, loc));
    }

    public static boolean isLivestock(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.FEAR_DRAGONS, entity.getType());
    }

    public static boolean isVillager(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.VILLAGERS, entity.getType());
    }

    public static boolean isSheep(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.SHEEP, entity.getType());
    }

    public static boolean isChicken(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.CHICKENS, entity.getType());
    }

    public static boolean isCockatriceTarget(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.COCKATRICE_TARGETS, entity.getType());
    }

    public static boolean doesScareCockatrice(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.SCARES_COCKATRICES, entity.getType());
    }

    public static boolean isBlindMob(Entity entity) {
        return entity != null && isInEntityTag(IafTagRegistry.BLINDED, entity.getType());
    }

    public static boolean isRidingOrBeingRiddenBy(final Entity first, final Entity entityIn) {
        if (first == null || entityIn == null) {
            return false;
        }

        for (final Entity entity : first.getPassengers()) {
            if (entity.equals(entityIn) || isRidingOrBeingRiddenBy(entity, entityIn)) {
                return true;
            }
        }

        return false;
    }

    public void onArrowCollide(final ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult result) {
            Entity shotEntity = result.getEntity();

            if (shotEntity instanceof EntityGhost) {
                event.setCanceled(true);
            } else if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() != null) {
                Entity shootingEntity = arrow.getOwner();

                if (shootingEntity instanceof LivingEntity && isRidingOrBeingRiddenBy(shootingEntity, shotEntity)) {
                    if (shotEntity instanceof TamableAnimal tamable && tamable.isTame() && shotEntity.isAlliedTo(shootingEntity)) {
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    private static final String[] VILLAGE_TYPES = new String[]{"plains", "desert", "snowy", "savanna", "taiga"};

    public static void addNewVillageBuilding(final ServerAboutToStartEvent event) {
        if (IafConfig.villagerHouseWeight > 0) {
            Registry<StructureTemplatePool> templatePoolRegistry = event.getServer().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
            Registry<StructureProcessorList> processorListRegistry = event.getServer().registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST);
            for (String type : VILLAGE_TYPES) {
                IafVillagerRegistry.addBuildingToPool(templatePoolRegistry, processorListRegistry, Identifier.parse("village/" + type + "/houses"), "iceandfire:village/" + type + "_scriber_1", IafConfig.villagerHouseWeight);
            }
        }

    }

    public void onPlayerAttackMob(AttackEntityEvent event) {
        if (event.getTarget() instanceof EntityMutlipartPart && event.getEntity() instanceof Player) {
            event.setCanceled(true);
            Entity parent = ((EntityMutlipartPart) event.getTarget()).getParent();
            try {
                //If the attacked entity is the parent itself parent will be null and also doesn't have to be attacked
                if (parent != null)
                    ((Player) event.getEntity()).attack(parent);
            } catch (Exception e) {
                IceAndFire.LOGGER.warn("Exception thrown while interacting with entity.", e);
            }
            int extraData = 0;
            if (event.getTarget() instanceof EntityHydraHead && parent instanceof EntityHydra) {
                extraData = ((EntityHydraHead) event.getTarget()).headIndex;
                ((EntityHydra) parent).triggerHeadFlags(extraData);
            }
            if (event.getTarget().level().isClientSide() && parent != null) {
                IceAndFire.sendMSGToServer(new MessagePlayerHitMultipart(parent.getId(), extraData));
            }
        }
    }

    public void onEntityFall(final LivingFallEvent event) {
        if (event.getEntity() instanceof Player) {
            EntityDataProvider.getCapability(event.getEntity()).ifPresent(data -> {
                if (data.miscData.hasDismounted) {
                    event.setDamageMultiplier(0);
                    data.miscData.setDismounted(false);
                }
            });
        }
    }


    public void onEntityDamage(LivingHurtEvent event) {
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            float multi = 1;
            if (event.getEntity().getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ItemTrollArmor) {
                multi -= 0.1f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ItemTrollArmor) {
                multi -= 0.3f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ItemTrollArmor) {
                multi -= 0.2f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ItemTrollArmor) {
                multi -= 0.1f;
            }
            event.setAmount(event.getAmount() * multi);
        }
        if (event.getSource().is(IafDamageRegistry.DRAGON_FIRE_TYPE) || event.getSource().is(IafDamageRegistry.DRAGON_ICE_TYPE) || event.getSource().is(IafDamageRegistry.DRAGON_LIGHTNING_TYPE)) {
            float multi = 1;
            if (event.getEntity().getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ItemScaleArmor ||
                    event.getEntity().getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ItemDragonsteelArmor) {
                multi -= 0.1f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ItemScaleArmor ||
                    event.getEntity().getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ItemDragonsteelArmor) {
                multi -= 0.3f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ItemScaleArmor ||
                    event.getEntity().getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ItemDragonsteelArmor) {
                multi -= 0.2f;
            }
            if (event.getEntity().getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ItemScaleArmor ||
                    event.getEntity().getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ItemDragonsteelArmor) {
                multi -= 0.1f;
            }
            event.setAmount(event.getAmount() * multi);
        }
    }

    public void onEntityDrop(LivingDropsEvent event) {
        if (event.getEntity() instanceof WitherSkeleton) {
            event.getDrops().add(new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(IafItemRegistry.WITHERBONE.get(), event.getEntity().getRandom().nextInt(2))));
        }
    }

    // Port: was @SubscribeEvent(priority = EventPriority.LOWEST), fired last by fireLivingDrops
    public void makeItemDropsFireImmune(final LivingDropsEvent event) {
        boolean makeFireImmune = false;

        if (event.getSource().getDirectEntity() instanceof LightningBolt bolt && bolt.entityTags().contains(BOLT_DONT_DESTROY_LOOT)) {
            makeFireImmune = true;
        } else if (event.getSource().getEntity() instanceof Player player && player.getItemInHand(player.getUsedItemHand()).is(IafItemTags.MAKE_ITEM_DROPS_FIREIMMUNE)) {
            makeFireImmune = true;
        }

        if (makeFireImmune) {
            Set<ItemEntity> fireImmuneDrops = event.getDrops().stream().map(itemEntity -> new ItemEntity(itemEntity.level(), itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), itemEntity.getItem()) {
                @Override
                public boolean fireImmune() {
                    return true;
                }
            }).collect(Collectors.toSet());

            event.getDrops().clear();
            event.getDrops().addAll(fireImmuneDrops);
        }
    }

    public void onLivingAttacked(final LivingAttackEvent event) {
        if (event.getSource() != null && event.getSource().getEntity() != null) {
            Entity attacker = event.getSource().getEntity();

            if (attacker instanceof LivingEntity) {
                EntityDataProvider.getCapability(attacker).ifPresent(data -> {
                    if (data.miscData.loveTicks > 0) {
                        event.setCanceled(true);
                    }
                });

                if (isChicken(event.getEntity())) {
                    signalChickenAlarm(event.getEntity(), (LivingEntity) attacker);
                } else if (DragonUtils.isVillager(event.getEntity())) {
                    signalAmphithereAlarm(event.getEntity(), (LivingEntity) attacker);
                }
            }
        }

    }

    public void onLivingSetTarget(LivingChangeTargetEvent event) {
        final LivingEntity target = event.getOriginalTarget();
        if (target != null) {
            final LivingEntity attacker = event.getEntity();
            if (isChicken(target)) {
                signalChickenAlarm(target, attacker);
            } else if (DragonUtils.isVillager(target)) {
                signalAmphithereAlarm(target, attacker);
            }
        }
    }

    public void onPlayerAttack(final AttackEntityEvent event) {
        if (event.getTarget() != null && isSheep(event.getTarget())) {
            float dist = IafConfig.cyclopesSheepSearchLength;
            final List<Entity> list = event.getTarget().level().getEntities(event.getEntity(), event.getEntity().getBoundingBox().expandTowards(dist, dist, dist));
            if (!list.isEmpty()) {
                for (final Entity entity : list) {
                    if (entity instanceof EntityCyclops cyclops) {
                        if (!cyclops.isBlinded() && !event.getEntity().isCreative()) {
                            cyclops.setTarget(event.getEntity());
                        }
                    }
                }
            }
        }

        if (event.getTarget() instanceof EntityStoneStatue statue) {
            statue.setHealth(statue.getMaxHealth());

            if (event.getEntity() != null) {
                ItemStack stack = event.getEntity().getMainHandItem();
                event.getTarget().playSound(SoundEvents.STONE_BREAK, 2, 0.5F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.5F);

                // Port: Item#isCorrectToolForDrops(BlockState) now takes the stack (ItemStack#isCorrectToolForDrops)
                if (stack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState()) || stack.getItem().getDescriptionId().contains("pickaxe")) {
                    event.setCanceled(true);
                    statue.setCrackAmount(statue.getCrackAmount() + 1);

                    if (statue.getCrackAmount() > 9) {
                        // Port: entities are saved through ValueOutput now
                        TagValueOutput writtenOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, event.getTarget().registryAccess());
                        event.getTarget().saveWithoutId(writtenOutput);
                        CompoundTag writtenTag = writtenOutput.buildResult();
                        event.getTarget().playSound(SoundEvents.STONE_BREAK, 2, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.5F);
                        event.getTarget().remove(Entity.RemovalReason.KILLED);

                        if (EnchantmentHelper.getItemEnchantmentLevel(statue.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), stack) > 0) {
                            ItemStack statuette = new ItemStack(IafItemRegistry.STONE_STATUE.get());
                            // Port: item NBT lives in minecraft:custom_data (ItemNbt), entity data is written through ValueOutput
                            ItemNbt.update(statuette, tag -> {
                                tag.putBoolean("IAFStoneStatuePlayerEntity", statue.getTrappedEntityTypeString().equalsIgnoreCase("minecraft:player"));
                                tag.putString("IAFStoneStatueEntityID", statue.getTrappedEntityTypeString());
                                tag.put("IAFStoneStatueNBT", writtenTag);
                                TagValueOutput statueOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, statue.registryAccess());
                                statue.addAdditionalSaveData(statueOutput);
                                tag.merge(statueOutput.buildResult());
                            });

                            if (!statue.level().isClientSide()) {
                                statue.spawnAtLocation((ServerLevel) statue.level(), statuette, 1);
                            }
                        } else {
                            if (!statue.level().isClientSide()) {
                                // Port: spawnAtLocation(ItemLike, int) - the int is the y offset, as in the original
                                statue.spawnAtLocation((ServerLevel) statue.level(), new ItemStack(Blocks.COBBLESTONE.asItem()), 2 + event.getEntity().getRandom().nextInt(4));
                            }
                        }

                        statue.remove(Entity.RemovalReason.KILLED);
                    }
                }
            }
        }
    }

    public void onEntityDie(LivingDeathEvent event) {
        EntityDataProvider.getCapability(event.getEntity()).ifPresent(data -> {
            if (event.getEntity().level().isClientSide()) {
                return;
            }

            if (!data.chainData.getChainedTo().isEmpty()) {
                ItemEntity entityitem = new ItemEntity(event.getEntity().level(),
                        event.getEntity().getX(),
                        event.getEntity().getY() + 1,
                        event.getEntity().getZ(),
                        new ItemStack(IafItemRegistry.CHAIN.get(), data.chainData.getChainedTo().size()));
                entityitem.setDefaultPickUpDelay();
                event.getEntity().level().addFreshEntity(entityitem);

                data.chainData.clearChains();
            }
        });

        // Port: spawnAtLocation needs the ServerLevel (on the client the original call did not add an entity)
        if (event.getEntity().getUUID().equals(ServerEvents.ALEX_UUID) && event.getEntity().level() instanceof ServerLevel serverLevel) {
            event.getEntity().spawnAtLocation(serverLevel, new ItemStack(IafItemRegistry.WEEZER_BLUE_ALBUM.get()), 1);
        }

        if (event.getEntity() instanceof Player && IafConfig.ghostsFromPlayerDeaths) {
            Entity attacker = event.getEntity().getLastHurtByMob();
            if (attacker instanceof Player && event.getEntity().getRandom().nextInt(3) == 0) {
                CombatTracker combat = event.getEntity().getCombatTracker();
                CombatEntry entry = ((CombatTrackerAccessor) combat).iceandfire$getMostSignificantFall();
                boolean flag = entry != null && (entry.source().is(DamageTypes.FALL) || entry.source().is(DamageTypes.DROWN) || entry.source().is(DamageTypes.LAVA));
                if (event.getEntity().hasEffect(MobEffects.POISON)) {
                    flag = true;
                }
                if (flag) {
                    Level world = event.getEntity().level();
                    EntityGhost ghost = IafEntityRegistry.GHOST.get().create(world, EntitySpawnReason.SPAWNER);
                    ghost.copyPosition(event.getEntity());
                    if (!world.isClientSide()) {
                        ghost.finalizeSpawn((ServerLevelAccessor) world, ((ServerLevelAccessor) world).getCurrentDifficultyAt(event.getEntity().blockPosition()), EntitySpawnReason.SPAWNER, null);
                        world.addFreshEntity(ghost);
                    }
                    ghost.setDaytimeMode(true);
                }
            }
        }
    }

    public void onEntityStopUsingItem(LivingEntityUseItemEvent.Tick event) {
        if (event.getItem().getItem() instanceof ItemDeathwormGauntlet || event.getItem().getItem() instanceof ItemCockatriceScepter) {
            event.setDuration(20);
        }
    }

    public void onEntityUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() != null && event.getEntity().getXRot() > 87 && event.getEntity().getVehicle() != null && event.getEntity().getVehicle() instanceof EntityDragonBase) {
            ((EntityDragonBase) event.getEntity().getVehicle()).mobInteract(event.getEntity(), event.getHand());
        }
/*        if (event.getEntity() instanceof EntityDragonBase && !event.getEntity().isAlive()) {
            event.setResult(Event.Result.DENY);
            ((EntityDragonBase) event.getEntityLiving()).mobInteract(event.getPlayer(), event.getHand());
        }*/
    }

    public void onEntityUpdate(LivingEvent.LivingTickEvent event) {
        if (AiDebug.isEnabled() && event.getEntity() instanceof Mob && AiDebug.contains((Mob) event.getEntity())) {
            AiDebug.logData();
        }
    }

    public void onEntityInteract(final PlayerInteractEvent.EntityInteract event) {
        // Handle chain removal
        if (event.getTarget() instanceof LivingEntity target) {
            EntityDataProvider.getCapability(target).ifPresent(data -> {
                if (data.chainData.isChainedTo(event.getEntity())) {
                    data.chainData.removeChain(event.getEntity());

                    if (!event.getLevel().isClientSide()) {
                        event.getTarget().spawnAtLocation((ServerLevel) event.getLevel(), new ItemStack(IafItemRegistry.CHAIN.get()), 1);
                    }

                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                }
            });
        }

        // Handle debug path render
        if (!event.getLevel().isClientSide() && event.getTarget() instanceof Mob && event.getItemStack().getItem() == Items.STICK) {
            if (AiDebug.isEnabled())
                AiDebug.addEntity((Mob) event.getTarget());
            if (Pathfinding.isDebug()) {
                if (AbstractPathJob.trackingMap.getOrDefault(event.getEntity(), UUID.randomUUID()).equals(event.getTarget().getUUID())) {
                    AbstractPathJob.trackingMap.remove(event.getEntity());
                    IceAndFire.sendMSGToPlayer(new MessageSyncPath(new HashSet<>(), new HashSet<>(), new HashSet<>()), (ServerPlayer) event.getEntity());
                } else {
                    AbstractPathJob.trackingMap.put(event.getEntity(), event.getTarget().getUUID());
                }
            }
        }
    }

    // TODO :: Can this be moved into the item itself?
    public static void onPlayerLeftClick(PlayerInteractEvent.LeftClickEmpty event) {
        onLeftClick(event.getEntity(), event.getItemStack());
        if (event.getLevel().isClientSide()) {
            IceAndFire.sendMSGToServer(new MessageSwingArm());
        }
    }

    public static void onLeftClick(final Player playerEntity, final ItemStack stack) {
        if (stack.getItem() == IafItemRegistry.GHOST_SWORD.get()) {
            ItemGhostSword.spawnGhostSwordEntity(stack, playerEntity);
        }
    }

    public void onPlayerRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() != null && (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof AbstractChestBlock) && !event.getEntity().isCreative()) {
            float dist = IafConfig.dragonGoldSearchLength;
            final List<Entity> list = event.getLevel().getEntities(event.getEntity(), event.getEntity().getBoundingBox().inflate(dist, dist, dist));
            if (!list.isEmpty()) {
                for (final Entity entity : list) {
                    if (entity instanceof EntityDragonBase dragon) {
                        if (!dragon.isTame() && !dragon.isModelDead() && !dragon.isOwnedBy(event.getEntity())) {
                            dragon.setInSittingPose(false);
                            dragon.setOrderedToSit(false);
                            dragon.setTarget(event.getEntity());
                        }
                    }
                }
            }
        }
        if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof WallBlock) {
            ItemChain.attachToFence(event.getEntity(), event.getLevel(), event.getPos());
        }
    }

    public void onBreakBlock(BlockEvent.BreakEvent event) {
        if (event.getPlayer() != null && (event.getState().getBlock() instanceof AbstractChestBlock || event.getState().getBlock() == IafBlockRegistry.GOLD_PILE.get() || event.getState().getBlock() == IafBlockRegistry.SILVER_PILE.get() || event.getState().getBlock() == IafBlockRegistry.COPPER_PILE.get())) {
            final float dist = IafConfig.dragonGoldSearchLength;
            List<Entity> list = event.getLevel().getEntities(event.getPlayer(), event.getPlayer().getBoundingBox().inflate(dist, dist, dist));
            if (list.isEmpty()) return;

            for (Entity entity : list) {
                if (entity instanceof EntityDragonBase dragon) {
                    if (!dragon.isTame() && !dragon.isModelDead() && !dragon.isOwnedBy(event.getPlayer()) && !event.getPlayer().isCreative()) {
                        dragon.setInSittingPose(false);
                        dragon.setOrderedToSit(false);
                        dragon.setTarget(event.getPlayer());
                    }
                }
            }
        }
    }

    // Port: this listener was never registered in the original (FIXME :: Unused). Kept for reference; with Fabric it
    // would be a LootTableEvents.MODIFY listener.
    // //@SubscribeEvent // FIXME :: Unused
    // public static void onChestGenerated(LootTableLoadEvent event) {
    //     final Identifier eventName = event.getName();
    //     final boolean condition1 = eventName.equals(BuiltInLootTables.SIMPLE_DUNGEON)
    //             || eventName.equals(BuiltInLootTables.ABANDONED_MINESHAFT)
    //             || eventName.equals(BuiltInLootTables.DESERT_PYRAMID)
    //             || eventName.equals(BuiltInLootTables.JUNGLE_TEMPLE)
    //             || eventName.equals(BuiltInLootTables.STRONGHOLD_CORRIDOR)
    //             || eventName.equals(BuiltInLootTables.STRONGHOLD_CROSSING);
    //
    //     if (condition1 || eventName.equals(BuiltInLootTables.VILLAGE_CARTOGRAPHER)) {
    //         LootPoolEntryContainer.Builder item = LootItem.lootTableItem(IafItemRegistry.MANUSCRIPT.get()).setQuality(20).setWeight(5);
    //         LootPool.Builder builder = new LootPool.Builder().name("iaf_manuscript").add(item).when(LootItemRandomChanceCondition.randomChance(0.35f)).setRolls(UniformGenerator.between(1, 4)).setBonusRolls(UniformGenerator.between(0, 3));
    //         event.getTable().addPool(builder.build());
    //     }
    //     if (condition1
    //             || eventName.equals(BuiltInLootTables.IGLOO_CHEST)
    //             || eventName.equals(BuiltInLootTables.WOODLAND_MANSION)
    //             || eventName.equals(BuiltInLootTables.VILLAGE_TOOLSMITH)
    //             || eventName.equals(BuiltInLootTables.VILLAGE_ARMORER)) {
    //
    //
    //         LootPoolEntryContainer.Builder item = LootItem.lootTableItem(IafItemRegistry.SILVER_INGOT.get()).setQuality(15).setWeight(12);
    //         LootPool.Builder builder = new LootPool.Builder().name("iaf_silver_ingot").add(item).when(LootItemRandomChanceCondition.randomChance(0.5f)).setRolls(UniformGenerator.between(1, 3)).setBonusRolls(UniformGenerator.between(0, 3));
    //         event.getTable().addPool(builder.build());
    //
    //     } else if ((event.getName().equals(WorldGenFireDragonCave.FIRE_DRAGON_CHEST)
    //             || event.getName().equals(WorldGenFireDragonCave.FIRE_DRAGON_CHEST_MALE)
    //             || event.getName().equals(WorldGenIceDragonCave.ICE_DRAGON_CHEST)
    //             || event.getName().equals(WorldGenIceDragonCave.ICE_DRAGON_CHEST_MALE)
    //             || event.getName().equals(WorldGenLightningDragonCave.LIGHTNING_DRAGON_CHEST)
    //             || event.getName().equals(WorldGenLightningDragonCave.LIGHTNING_DRAGON_CHEST_MALE))) {
    //         LootPoolEntryContainer.Builder item = LootItem.lootTableItem(IafItemRegistry.WEEZER_BLUE_ALBUM.get()).setQuality(100).setWeight(1);
    //         LootPool.Builder builder = new LootPool.Builder().name("iaf_weezer").add(item).when(LootItemRandomChanceCondition.randomChance(0.01f)).setRolls(UniformGenerator.between(1, 1));
    //         event.getTable().addPool(builder.build());
    //     }
    // }

    public void onPlayerLeaveEvent(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null && !event.getEntity().getPassengers().isEmpty()) {
            for (Entity entity : event.getEntity().getPassengers()) {
                entity.stopRiding();
            }
        }
    }

    public void onEntityJoinWorld(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        try {
            if (isSheep(mob) && mob instanceof Animal animal) {
                ((MobGoalSelectorAccessor) animal).iceandfire$getGoalSelector().addGoal(8, new EntitySheepAIFollowCyclops(animal, 1.2D));
            }
            if (isVillager(mob) && IafConfig.villagersFearDragons) {
                ((MobGoalSelectorAccessor) mob).iceandfire$getGoalSelector().addGoal(1, new VillagerAIFearUntamed((PathfinderMob) mob, LivingEntity.class, 8.0F, 0.8D, 0.8D, VILLAGER_FEAR));
            }
            if (isLivestock(mob) && IafConfig.animalsFearDragons) {
                ((MobGoalSelectorAccessor) mob).iceandfire$getGoalSelector().addGoal(1, new VillagerAIFearUntamed((PathfinderMob) mob, LivingEntity.class, 30, 1.0D, 0.5D, entity -> entity instanceof IAnimalFear && ((IAnimalFear) entity).shouldAnimalsFear(mob)));
            }
        } catch (Exception e) {
            IceAndFire.LOGGER.warn("Tried to add unique behaviors to vanilla mobs and encountered an error");
        }
    }

    // TODO(port): no VillagerTradesEvent in 26.3, trades are data driven (see register())
    // public void onVillagerTrades(VillagerTradesEvent event) {
    //     if (event.getType() == IafVillagerRegistry.SCRIBE.get()) {
    //         IafVillagerRegistry.addScribeTrades(event.getTrades());
    //     }
    // }

    public static String BOLT_DONT_DESTROY_LOOT = "iceandfire.bolt_skip_loot";

    public void onLightningHit(final EntityStruckByLightningEvent event) {
        if ((event.getEntity() instanceof ItemEntity || event.getEntity() instanceof ExperienceOrb) && event.getLightning().entityTags().contains(BOLT_DONT_DESTROY_LOOT)) {
            event.setCanceled(true);
        } else if (event.getLightning().entityTags().contains(event.getEntity().getStringUUID())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Port: entry points for the Forge events Fabric API does not provide. Called from the mixins listed next to each
    // method; they keep the Forge firing points (see the Forge 1.20.1 patches) and cancel semantics.
    // ------------------------------------------------------------------------------------------------------------

    /** ProjectileImpactEvent, fired from ProjectileMixin (Projectile#hitTargetOrDeflectSelf). @return true if canceled */
    public static boolean fireProjectileImpact(final Entity projectile, final HitResult hitResult) {
        ProjectileImpactEvent event = new ProjectileImpactEvent(projectile, hitResult);
        INSTANCE.onArrowCollide(event);
        return event.isCanceled();
    }

    /** AttackEntityEvent, fired from PlayerMixin at the start of Player#attack. @return true if canceled */
    public static boolean fireAttackEntity(final Player player, final Entity target) {
        AttackEntityEvent event = new AttackEntityEvent(player, target);
        // Both listeners have the default priority; a canceled event is not passed to further listeners
        INSTANCE.onPlayerAttackMob(event);
        if (!event.isCanceled()) {
            INSTANCE.onPlayerAttack(event);
        }
        return event.isCanceled();
    }

    /** LivingFallEvent, fired from LivingEntityMixin at the start of LivingEntity#causeFallDamage. @return the new damage multiplier */
    public static float fireLivingFall(final LivingEntity entity, final double distance, final float damageMultiplier) {
        LivingFallEvent event = new LivingFallEvent(entity, distance, damageMultiplier);
        INSTANCE.onEntityFall(event);
        return event.getDamageMultiplier();
    }

    /** LivingHurtEvent, fired from LivingEntityMixin / PlayerMixin in actuallyHurt. @return the new damage amount */
    public static float fireLivingHurt(final LivingEntity entity, final DamageSource source, final float amount) {
        LivingHurtEvent event = new LivingHurtEvent(entity, source, amount);
        INSTANCE.onEntityDamage(event);
        return event.getAmount();
    }

    /** LivingDropsEvent, fired from LivingEntityMixin at the end of LivingEntity#dropAllDeathLoot with the captured drops. @return true if canceled */
    public static boolean fireLivingDrops(final LivingEntity entity, final DamageSource source, final Collection<ItemEntity> drops) {
        LivingDropsEvent event = new LivingDropsEvent(entity, source, drops);
        INSTANCE.onEntityDrop(event);
        // EventPriority.LOWEST
        INSTANCE.makeItemDropsFireImmune(event);
        return event.isCanceled();
    }

    /** LivingAttackEvent, fired from LivingEntityMixin / PlayerMixin at the start of hurtServer. @return true if canceled */
    public static boolean fireLivingAttack(final LivingEntity entity, final DamageSource source, final float amount) {
        LivingAttackEvent event = new LivingAttackEvent(entity, source, amount);
        INSTANCE.onLivingAttacked(event);
        return event.isCanceled();
    }

    /** LivingChangeTargetEvent, fired from MobMixin (Mob#setTarget) and StartAttackingMixin (brain targets). */
    public static void fireLivingChangeTarget(final LivingEntity entity, final @Nullable LivingEntity originalTarget) {
        INSTANCE.onLivingSetTarget(new LivingChangeTargetEvent(entity, originalTarget));
    }

    /** LivingDeathEvent, fired from LivingEntityMixin / ServerPlayerMixin at the start of die. @return true if canceled */
    public static boolean fireLivingDeath(final LivingEntity entity, final DamageSource source) {
        LivingDeathEvent event = new LivingDeathEvent(entity, source);
        INSTANCE.onEntityDie(event);
        return event.isCanceled();
    }

    /** LivingEntityUseItemEvent.Tick, fired from LivingEntityMixin at the start of LivingEntity#updateUsingItem. @return the new duration */
    public static int fireItemUseTick(final LivingEntity entity, final ItemStack item, final int duration) {
        LivingEntityUseItemEvent.Tick event = new LivingEntityUseItemEvent.Tick(entity, item, duration);
        INSTANCE.onEntityStopUsingItem(event);
        return event.getDuration();
    }

    /** LivingEvent.LivingTickEvent, fired from LivingEntityMixin at the start of LivingEntity#tick. */
    public static void fireLivingTick(final LivingEntity entity) {
        INSTANCE.onEntityUpdate(new LivingEvent.LivingTickEvent(entity));
    }

    /** MobSpawnEvent.FinalizeSpawn, fired from MobMixin at the start of Mob#finalizeSpawn. */
    public static void fireFinalizeSpawn(final Mob mob) {
        INSTANCE.onEntityJoinWorld(new MobSpawnEvent.FinalizeSpawn(mob));
    }

    /** EntityStruckByLightningEvent, fired from LightningBoltMixin before Entity#thunderHit. @return true if canceled */
    public static boolean fireStruckByLightning(final Entity entity, final LightningBolt lightning) {
        EntityStruckByLightningEvent event = new EntityStruckByLightningEvent(entity, lightning);
        INSTANCE.onLightningHit(event);
        return event.isCanceled();
    }

    /** PlayerInteractEvent.LeftClickEmpty, fired (client only) from mixin.client.MinecraftLeftClickEmptyMixin. */
    public static void fireLeftClickEmpty(final Player player) {
        onPlayerLeftClick(new PlayerInteractEvent.LeftClickEmpty(player));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Port: minimal stand-ins for the Forge event classes used by the listeners above.
    // ------------------------------------------------------------------------------------------------------------

    public static class ServerAboutToStartEvent extends Event {
        private final MinecraftServer server;

        public ServerAboutToStartEvent(MinecraftServer server) {
            this.server = server;
        }

        public MinecraftServer getServer() {
            return server;
        }
    }

    @Cancelable
    public static class ProjectileImpactEvent extends Event {
        private final Entity projectile;
        private final HitResult ray;

        public ProjectileImpactEvent(Entity projectile, HitResult ray) {
            this.projectile = projectile;
            this.ray = ray;
        }

        public Entity getEntity() {
            return projectile;
        }

        public HitResult getRayTraceResult() {
            return ray;
        }
    }

    @Cancelable
    public static class AttackEntityEvent extends Event {
        private final Player player;
        private final Entity target;

        public AttackEntityEvent(Player player, Entity target) {
            this.player = player;
            this.target = target;
        }

        public Player getEntity() {
            return player;
        }

        public Entity getTarget() {
            return target;
        }
    }

    public static class LivingEvent extends Event {
        private final LivingEntity entity;

        public LivingEvent(LivingEntity entity) {
            this.entity = entity;
        }

        public LivingEntity getEntity() {
            return entity;
        }

        public static class LivingTickEvent extends LivingEvent {
            public LivingTickEvent(LivingEntity entity) {
                super(entity);
            }
        }
    }

    @Cancelable
    public static class LivingFallEvent extends LivingEvent {
        private double distance;
        private float damageMultiplier;

        public LivingFallEvent(LivingEntity entity, double distance, float damageMultiplier) {
            super(entity);
            this.distance = distance;
            this.damageMultiplier = damageMultiplier;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public float getDamageMultiplier() {
            return damageMultiplier;
        }

        public void setDamageMultiplier(float damageMultiplier) {
            this.damageMultiplier = damageMultiplier;
        }
    }

    @Cancelable
    public static class LivingHurtEvent extends LivingEvent {
        private final DamageSource source;
        private float amount;

        public LivingHurtEvent(LivingEntity entity, DamageSource source, float amount) {
            super(entity);
            this.source = source;
            this.amount = amount;
        }

        public DamageSource getSource() {
            return source;
        }

        public float getAmount() {
            return amount;
        }

        public void setAmount(float amount) {
            this.amount = amount;
        }
    }

    @Cancelable
    public static class LivingAttackEvent extends LivingEvent {
        private final DamageSource source;
        private final float amount;

        public LivingAttackEvent(LivingEntity entity, DamageSource source, float amount) {
            super(entity);
            this.source = source;
            this.amount = amount;
        }

        public DamageSource getSource() {
            return source;
        }

        public float getAmount() {
            return amount;
        }
    }

    @Cancelable
    public static class LivingDropsEvent extends LivingEvent {
        private final DamageSource source;
        private final Collection<ItemEntity> drops;

        public LivingDropsEvent(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops) {
            super(entity);
            this.source = source;
            this.drops = drops;
        }

        public DamageSource getSource() {
            return source;
        }

        public Collection<ItemEntity> getDrops() {
            return drops;
        }
    }

    @Cancelable
    public static class LivingDeathEvent extends LivingEvent {
        private final DamageSource source;

        public LivingDeathEvent(LivingEntity entity, DamageSource source) {
            super(entity);
            this.source = source;
        }

        public DamageSource getSource() {
            return source;
        }
    }

    @Cancelable
    public static class LivingChangeTargetEvent extends LivingEvent {
        private final @Nullable LivingEntity originalTarget;

        public LivingChangeTargetEvent(LivingEntity entity, @Nullable LivingEntity originalTarget) {
            super(entity);
            this.originalTarget = originalTarget;
        }

        public @Nullable LivingEntity getOriginalTarget() {
            return originalTarget;
        }
    }

    public static class LivingEntityUseItemEvent extends LivingEvent {
        private final ItemStack item;
        private int duration;

        public LivingEntityUseItemEvent(LivingEntity entity, ItemStack item, int duration) {
            super(entity);
            this.item = item;
            this.duration = duration;
        }

        public ItemStack getItem() {
            return item;
        }

        public int getDuration() {
            return duration;
        }

        public void setDuration(int duration) {
            this.duration = duration;
        }

        @Cancelable
        public static class Tick extends LivingEntityUseItemEvent {
            public Tick(LivingEntity entity, ItemStack item, int duration) {
                super(entity, item, duration);
            }
        }
    }

    public static class MobSpawnEvent {
        @Cancelable
        public static class FinalizeSpawn extends LivingEvent {
            public FinalizeSpawn(Mob mob) {
                super(mob);
            }

            @Override
            public Mob getEntity() {
                return (Mob) super.getEntity();
            }
        }
    }

    @Cancelable
    public static class EntityStruckByLightningEvent extends Event {
        private final Entity entity;
        private final LightningBolt lightning;

        public EntityStruckByLightningEvent(Entity entity, LightningBolt lightning) {
            this.entity = entity;
            this.lightning = lightning;
        }

        public Entity getEntity() {
            return entity;
        }

        public LightningBolt getLightning() {
            return lightning;
        }
    }

    public static class PlayerEvent extends Event {
        private final Player player;

        public PlayerEvent(Player player) {
            this.player = player;
        }

        public Player getEntity() {
            return player;
        }

        public static class PlayerLoggedOutEvent extends PlayerEvent {
            public PlayerLoggedOutEvent(Player player) {
                super(player);
            }
        }
    }

    public static class PlayerInteractEvent extends PlayerEvent {
        private final InteractionHand hand;
        private final BlockPos pos;
        private InteractionResult cancellationResult = InteractionResult.PASS;

        protected PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos) {
            super(player);
            this.hand = hand;
            this.pos = pos;
        }

        public InteractionHand getHand() {
            return hand;
        }

        public ItemStack getItemStack() {
            return getEntity().getItemInHand(hand);
        }

        public BlockPos getPos() {
            return pos;
        }

        public Level getLevel() {
            return getEntity().level();
        }

        public InteractionResult getCancellationResult() {
            return cancellationResult;
        }

        public void setCancellationResult(InteractionResult result) {
            this.cancellationResult = result;
        }

        @Cancelable
        public static class RightClickItem extends PlayerInteractEvent {
            public RightClickItem(Player player, Level level, InteractionHand hand) {
                super(player, hand, player.blockPosition());
            }
        }

        @Cancelable
        public static class EntityInteract extends PlayerInteractEvent {
            private final Entity target;

            public EntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
                super(player, hand, target.blockPosition());
                this.target = target;
            }

            public Entity getTarget() {
                return target;
            }
        }

        @Cancelable
        public static class RightClickBlock extends PlayerInteractEvent {
            private final BlockHitResult hitVec;

            public RightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitVec) {
                super(player, hand, hitVec.getBlockPos());
                this.hitVec = hitVec;
            }

            public BlockHitResult getHitVec() {
                return hitVec;
            }
        }

        public static class LeftClickEmpty extends PlayerInteractEvent {
            public LeftClickEmpty(Player player) {
                super(player, InteractionHand.MAIN_HAND, player.blockPosition());
            }
        }
    }

    public static class BlockEvent extends Event {
        private final Level level;
        private final BlockPos pos;
        private final BlockState state;

        public BlockEvent(Level level, BlockPos pos, BlockState state) {
            this.level = level;
            this.pos = pos;
            this.state = state;
        }

        public Level getLevel() {
            return level;
        }

        public BlockPos getPos() {
            return pos;
        }

        public BlockState getState() {
            return state;
        }

        @Cancelable
        public static class BreakEvent extends BlockEvent {
            private final Player player;

            public BreakEvent(Level level, BlockPos pos, BlockState state, Player player) {
                super(level, pos, state);
                this.player = player;
            }

            public Player getPlayer() {
                return player;
            }
        }
    }
}
