package com.github.alexthe666.iceandfire.item;

import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import com.github.alexthe666.iceandfire.compat.forge.NbtCompat;
import com.github.alexthe666.iceandfire.compat.forge.ItemNbt;
import net.minecraft.world.item.component.SwingAnimation;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.util.MyrmexHive;
import com.github.alexthe666.iceandfire.message.MessageGetMyrmexHive;
import com.github.alexthe666.iceandfire.message.MessageSetMyrmexHiveNull;
import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class ItemMyrmexStaff extends Item {

    public ItemMyrmexStaff(boolean jungle) {
        super(RegistrationContext.itemProps().stacksTo(1));
    }

    @Override
    public void onCraftedBy(ItemStack itemStack, Player player) {
        ItemNbt.setTag(itemStack, new CompoundTag());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot equipmentSlot) {
        // Port: 1.20.1 only ticked player inventories and passed the compartment index / selected flag
        if (!LegacyInventoryTick.isTicked(entity)) {
            return;
        }
        int itemSlot = LegacyInventoryTick.itemSlot(entity, stack, equipmentSlot);
        boolean isSelected = LegacyInventoryTick.isSelected(equipmentSlot);
        if (ItemNbt.getTag(stack) == null) {
            ItemNbt.setTag(stack, new CompoundTag());
            ItemNbt.update(stack, t -> NbtCompat.putUUID(t, "HiveUUID", new UUID(0, 0)));
        }
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand hand) {
        ItemStack itemStackIn = playerIn.getItemInHand(hand);
        if (playerIn.isShiftKeyDown()) {
            return super.use(worldIn, playerIn, hand);
        }
        if (ItemNbt.getTag(itemStackIn) != null && NbtCompat.hasUUID(ItemNbt.getTag(itemStackIn), "HiveUUID")) {
            UUID id = NbtCompat.getUUID(ItemNbt.getTag(itemStackIn), "HiveUUID");
            if (!worldIn.isClientSide()) {
                MyrmexHive hive = MyrmexWorldData.get(worldIn).getHiveFromUUID(id);
                MyrmexWorldData.addHive(worldIn, new MyrmexHive());
                if (hive != null) {
                    IceAndFire.sendMSGToAll(new MessageGetMyrmexHive(hive.toNBT()));
                } else {
                    IceAndFire.sendMSGToAll(new MessageSetMyrmexHiveNull());
                }
            } else if (id != null && !id.equals(new UUID(0, 0))) {
                IceAndFire.PROXY.openMyrmexStaffGui(itemStackIn);
            }
        }
        playerIn.swing(hand, SwingAnimation.DEFAULT, false);
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getPlayer().isShiftKeyDown()) {
            return super.useOn(context);
        } else {
            CompoundTag tag = ItemNbt.getTag(context.getPlayer().getItemInHand(context.getHand()));
            if (tag != null && NbtCompat.hasUUID(tag, "HiveUUID")) {
                UUID id = NbtCompat.getUUID(tag, "HiveUUID");
                if (!context.getLevel().isClientSide()) {
                    MyrmexHive hive = MyrmexWorldData.get(context.getLevel()).getHiveFromUUID(id);
                    if (hive != null) {
                        IceAndFire.sendMSGToAll(new MessageGetMyrmexHive(hive.toNBT()));
                    } else {
                        IceAndFire.sendMSGToAll(new MessageSetMyrmexHiveNull());
                    }
                } else if (id != null && !id.equals(new UUID(0, 0))) {
                    IceAndFire.PROXY.openMyrmexAddRoomGui(context.getPlayer().getItemInHand(context.getHand()), context.getClickedPos(), context.getPlayer().getDirection());
                }
            }
            context.getPlayer().swing(context.getHand(), SwingAnimation.DEFAULT, false);
            return InteractionResult.SUCCESS;
        }
    }
}
