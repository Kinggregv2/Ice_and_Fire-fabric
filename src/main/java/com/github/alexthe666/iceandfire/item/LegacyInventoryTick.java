package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Port: {@code Item#inventoryTick(stack, level, entity, int itemSlot, boolean isSelected)} became
 * {@code inventoryTick(stack, ServerLevel, entity, @Nullable EquipmentSlot)} and also runs for the equipment of every
 * living entity. 1.20.1 only ticked the items of a player inventory and passed the index inside the inventory
 * compartment (main 0-35, armor 0-3, offhand 0). This helper recovers those values.
 */
public final class LegacyInventoryTick {
    private LegacyInventoryTick() {
    }

    /** @return the 1.20.1 {@code itemSlot}, or -1 if the 1.20.1 inventory tick would not have run for this stack */
    public static int itemSlot(Entity owner, ItemStack stack, @Nullable EquipmentSlot slot) {
        if (!(owner instanceof Player player)) {
            return -1;
        }
        if (slot != null && slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
            return slot.getIndex();
        }
        if (slot == EquipmentSlot.OFFHAND) {
            return 0;
        }
        for (int i = 0; i < player.getInventory().getNonEquipmentItems().size(); i++) {
            if (player.getInventory().getNonEquipmentItems().get(i) == stack) {
                return i;
            }
        }
        return -1;
    }

    /** @return true if 1.20.1 would have ticked this stack (it is in a player inventory) */
    public static boolean isTicked(Entity owner) {
        return owner instanceof Player;
    }

    /** @return the 1.20.1 {@code isSelected} flag */
    public static boolean isSelected(@Nullable EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND;
    }
}
