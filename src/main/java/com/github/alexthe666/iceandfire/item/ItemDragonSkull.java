package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import com.github.alexthe666.iceandfire.compat.forge.ItemNbt;
import net.minecraft.core.component.DataComponents;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import com.github.alexthe666.iceandfire.entity.EntityDragonSkull;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class ItemDragonSkull extends Item {
    private final int dragonType;

    public ItemDragonSkull(int dragonType) {
        super(RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/.stacksTo(1));
        this.dragonType = dragonType;
    }

    static String getName(int type) {
        return "dragon_skull_%s".formatted(getType(type));
    }

    private static String getType(int type) {
        if (type == 2) {
            return "lightning";
        } else if (type == 1) {
            return "ice";
        } else {
            return "fire";
        }
    }

    @Override
    public void onCraftedBy(ItemStack itemStack, Player player) {
        ItemNbt.setTag(itemStack, new CompoundTag());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, @Nullable EquipmentSlot equipmentSlot) {
        // Port: 1.20.1 only ticked player inventories and passed the compartment index / selected flag
        if (!LegacyInventoryTick.isTicked(entityIn)) {
            return;
        }
        int itemSlot = LegacyInventoryTick.itemSlot(entityIn, stack, equipmentSlot);
        boolean isSelected = LegacyInventoryTick.isSelected(equipmentSlot);
        if (ItemNbt.getTag(stack) == null) {
            ItemNbt.setTag(stack, new CompoundTag());
            ItemNbt.update(stack, t -> t.putInt("Stage", 4));
            ItemNbt.update(stack, t -> t.putInt("DragonAge", 75));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        String iceorfire = "dragon." + getType(dragonType);
        tooltip.accept(Component.translatable(iceorfire).withStyle(ChatFormatting.GRAY));
        if (ItemNbt.getTag(stack) != null) {
            tooltip.accept(Component.translatable("dragon.stage").withStyle(ChatFormatting.GRAY).append(Component.literal(" " + ItemNbt.getTag(stack).getIntOr("Stage", 0))));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getPlayer().getItemInHand(context.getHand());
        /*
         * EntityDragonEgg egg = new EntityDragonEgg(worldIn);
         * egg.setPosition(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() +
         * 0.5); if(!worldIn.isRemote){ worldIn.spawnEntityInWorld(egg); }
         */
        if (ItemNbt.getTag(stack) != null) {
            EntityDragonSkull skull = new EntityDragonSkull(IafEntityRegistry.DRAGON_SKULL.get(), context.getLevel());
            skull.setDragonType(dragonType);
            skull.setStage(ItemNbt.getTag(stack).getIntOr("Stage", 0));
            skull.setDragonAge(ItemNbt.getTag(stack).getIntOr("DragonAge", 0));
            BlockPos offset = context.getClickedPos().relative(context.getClickedFace(), 1);
            skull.snapTo(offset.getX() + 0.5, offset.getY(), offset.getZ() + 0.5, 0, 0);
            float yaw = context.getPlayer().getYRot();
            if (context.getClickedFace() != Direction.UP) {
                yaw = context.getPlayer().getDirection().toYRot();
            }
            skull.setYaw(yaw);
            if (stack.has(DataComponents.CUSTOM_NAME)) {
                skull.setCustomName(stack.getHoverName());
            }
            if (!context.getLevel().isClientSide()) {
                context.getLevel().addFreshEntity(skull);
            }
            if (!context.getPlayer().isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;

    }
}
