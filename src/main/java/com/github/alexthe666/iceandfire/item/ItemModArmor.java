package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.citadel.server.item.CustomArmorMaterial;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import org.jspecify.annotations.Nullable;

import java.util.Calendar;
import java.util.Date;
import java.util.function.Consumer;

public class ItemModArmor extends IafArmorItem {

    public ItemModArmor(CustomArmorMaterial material, ArmorType slot) {
        super(material, slot, RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/);
    }

    // Port: getDescriptionId(ItemStack) is final now, the name is changed through getName(ItemStack)
    @Override
    public Component getName(ItemStack stack) {
        if (this == IafItemRegistry.EARPLUGS.get()) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            if (calendar.get(Calendar.MONTH) + 1 == 4 && calendar.get(Calendar.DATE) == 1) {
                return Component.translatable("item.iceandfire.air_pods");
            }
        }
        return super.getName(stack);
    }

    @Override
    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (this.material == IafItemRegistry.MYRMEX_DESERT_ARMOR_MATERIAL) {
            return (slot == EquipmentSlot.LEGS ? "iceandfire:textures/entity/equipment/humanoid_leggings/myrmex_desert.png" : "iceandfire:textures/entity/equipment/humanoid/myrmex_desert.png");
        }
        if (this.material == IafItemRegistry.MYRMEX_JUNGLE_ARMOR_MATERIAL) {
            return (slot == EquipmentSlot.LEGS ? "iceandfire:textures/entity/equipment/humanoid_leggings/myrmex_jungle.png" : "iceandfire:textures/entity/equipment/humanoid/myrmex_jungle.png");
        }
        if (this.material == IafItemRegistry.SHEEP_ARMOR_MATERIAL) {
            return (slot == EquipmentSlot.LEGS ? "iceandfire:textures/entity/equipment/humanoid_leggings/sheep_disguise.png" : "iceandfire:textures/entity/equipment/humanoid/sheep_disguise.png");
        }
        if (this.material == IafItemRegistry.EARPLUGS_ARMOR_MATERIAL) {
            return "iceandfire:textures/entity/equipment/humanoid/earplugs.png";
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (this == IafItemRegistry.EARPLUGS.get()) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            if (calendar.get(Calendar.MONTH) + 1 == 4 && calendar.get(Calendar.DATE) == 1) {
                tooltip.accept(Component.translatable("item.iceandfire.air_pods.desc").withStyle(ChatFormatting.GREEN));
            }
        }
        super.appendHoverText(stack, context, display, tooltip, flagIn);
    }
}
