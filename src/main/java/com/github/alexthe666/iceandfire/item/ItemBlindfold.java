package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class ItemBlindfold extends IafArmorItem {

    public ItemBlindfold() {
        super(IafItemRegistry.BLINDFOLD_ARMOR_MATERIAL, ArmorType.HELMET, RegistrationContext.itemProps());
    }

    // Port: Forge's onArmorTick (players only) -> inventoryTick for the armor slot (server side)
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (slot == this.type.getSlot() && owner instanceof Player player) {
            onArmorTick(stack, level, player);
        }
    }

    public void onArmorTick(ItemStack stack, Level world, Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "iceandfire:textures/entity/equipment/humanoid/blindfold.png";
    }
}
