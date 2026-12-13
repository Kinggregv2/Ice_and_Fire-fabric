package com.github.alexthe666.iceandfire.item;

import net.minecraft.network.chat.ComponentSerialization;
import com.github.alexthe666.iceandfire.compat.forge.NbtCompat;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import com.github.alexthe666.iceandfire.compat.forge.ItemNbt;
import net.minecraft.world.item.component.SwingAnimation;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class ItemDragonHorn extends Item {

    public ItemDragonHorn() {
        super((RegistrationContext.itemProps())/*.tab(IceAndFire.TAB_ITEMS)*/.stacksTo(1));
    }

    public static int getDragonType(ItemStack stack) {
        if (ItemNbt.getTag(stack) != null) {
            String id = ItemNbt.getTag(stack).getStringOr("DragonHornEntityID", "");
            if (IafItemHelper.entityTypeByString(id).isPresent()) {
                EntityType entityType = IafItemHelper.entityTypeByString(id).get();
                if (entityType == IafEntityRegistry.FIRE_DRAGON.get())
                    return 1;

                if (entityType == IafEntityRegistry.ICE_DRAGON.get())
                    return 2;

                if (entityType == IafEntityRegistry.LIGHTNING_DRAGON.get())
                    return 3;
            }
        }

        return 0;
    }


    @Override
    public void onCraftedBy(ItemStack itemStack, Player player) {
        ItemNbt.setTag(itemStack, new CompoundTag());
    }


    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player playerIn, LivingEntity target, InteractionHand hand) {
        ItemStack trueStack = playerIn.getItemInHand(hand);
        if (!playerIn.level().isClientSide() && hand == InteractionHand.MAIN_HAND && target instanceof EntityDragonBase && ((EntityDragonBase) target).isOwnedBy(playerIn) && (ItemNbt.getTag(trueStack) == null || (ItemNbt.getTag(trueStack) != null && ItemNbt.getTag(trueStack).getCompoundOrEmpty("EntityTag").isEmpty()))) {
            CompoundTag newTag = new CompoundTag();

            // Port: entities are saved through ValueOutput now
            TagValueOutput entityOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, playerIn.level().registryAccess());
            target.save(entityOutput);
            CompoundTag entityTag = entityOutput.buildResult();
            newTag.put("EntityTag", entityTag);

            newTag.putString("DragonHornEntityID", BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
            ItemNbt.setTag(trueStack, newTag);

            playerIn.swing(hand, SwingAnimation.DEFAULT, false);
            playerIn.level().playSound(playerIn, playerIn.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.NEUTRAL, 3.0F, 0.75F);
            target.remove(Entity.RemovalReason.DISCARDED);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }


    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP)
            return InteractionResult.FAIL;
        ItemStack stack = context.getItemInHand();
        if (ItemNbt.getTag(stack) != null && !ItemNbt.getTag(stack).getStringOr("DragonHornEntityID", "").isEmpty()) {
            Level world = context.getLevel();
            String id = ItemNbt.getTag(stack).getStringOr("DragonHornEntityID", "");
            EntityType type = IafItemHelper.entityTypeByString(id).orElse(null);
            if (type != null) {
                Entity entity = type.create(world, EntitySpawnReason.BUCKET);
                if (entity instanceof EntityDragonBase) {
                    EntityDragonBase dragon = (EntityDragonBase) entity;
                    dragon.load(TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), ItemNbt.getTag(stack).getCompoundOrEmpty("EntityTag")));
                }
                //Still needed to allow for intercompatibility
                if (ItemNbt.getTag(stack).contains("EntityUUID"))
                    entity.setUUID(NbtCompat.getUUID(ItemNbt.getTag(stack), "EntityUUID"));

                entity.absSnapTo(context.getClickedPos().getX() + 0.5D, (context.getClickedPos().getY() + 1), context.getClickedPos().getZ() + 0.5D, 180 + (context.getHorizontalDirection()).toYRot(), 0.0F);
                if (world.addFreshEntity(entity)) {
                    CompoundTag tag = ItemNbt.getTag(stack);
                    tag.remove("DragonHornEntityID");
                    tag.remove("EntityTag");
                    tag.remove("EntityUUID");
                    ItemNbt.setTag(stack, tag);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (ItemNbt.getTag(stack) != null) {
            CompoundTag entityTag = ItemNbt.getTag(stack).getCompoundOrEmpty("EntityTag");
            if (!entityTag.isEmpty()) {
                String id = ItemNbt.getTag(stack).getStringOr("DragonHornEntityID", "");
                if (IafItemHelper.entityTypeByString(id).isPresent()) {
                    EntityType type = IafItemHelper.entityTypeByString(id).get();
                    tooltip.accept((Component.translatable(type.getDescriptionId())).withStyle(getTextColorForEntityType(type)));
                    String name = (Component.translatable("dragon.unnamed")).getString();
                    // Port: CustomName is stored with the component codec now (was a JSON string)
                    if (entityTag.contains("CustomName")) {
                        Component component = entityTag.read("CustomName", ComponentSerialization.CODEC).orElse(null);
                        if (component != null)
                            name = component.getString();
                    }

                    tooltip.accept((Component.literal(name)).withStyle(ChatFormatting.GRAY));
                    String gender = (Component.translatable("dragon.gender")).getString() + " " + (Component.translatable(entityTag.getBooleanOr("Gender", false) ? "dragon.gender.male" : "dragon.gender.female")).getString();
                    tooltip.accept((Component.literal(gender)).withStyle(ChatFormatting.GRAY));
                    int stagenumber = entityTag.getIntOr("AgeTicks", 0) / 24000;
                    int stage1 = 0;
                    if (stagenumber >= 100) {
                        stage1 = 5;
                    } else if (stagenumber >= 75) {
                        stage1 = 4;
                    } else if (stagenumber >= 50) {
                        stage1 = 3;
                    } else if (stagenumber >= 25) {
                        stage1 = 2;
                    } else {
                        stage1 = 1;
                    }
                    String stage = (Component.translatable("dragon.stage")).getString() + " " + stage1 + " " + (Component.translatable("dragon.days.front")).getString() + stagenumber + " " + (Component.translatable("dragon.days.back")).getString();
                    tooltip.accept((Component.literal(stage)).withStyle(ChatFormatting.GRAY));
                }
            }

        }
    }

    private ChatFormatting getTextColorForEntityType(EntityType type) {
        if (type == IafEntityRegistry.FIRE_DRAGON.get())
            return ChatFormatting.DARK_RED;

        if (type == IafEntityRegistry.ICE_DRAGON.get())
            return ChatFormatting.BLUE;

        if (type == IafEntityRegistry.LIGHTNING_DRAGON.get())
            return ChatFormatting.DARK_PURPLE;

        return ChatFormatting.GRAY;
    }
}
