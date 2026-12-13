package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.citadel.server.item.CustomArmorMaterial;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemDeathwormArmor extends IafArmorItem {

    public ItemDeathwormArmor(CustomArmorMaterial material, ArmorType slot) {
        super(material, slot, RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/);
    }


    // Port: IClientItemExtensions#getHumanoidArmorModel moved to the client (Fabric ArmorRenderer):
    // return new ModelDeathWormArmor(ModelDeathWormArmor.getBakedModel(armorSlot == EquipmentSlot.LEGS || armorSlot == EquipmentSlot.HEAD));


    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (this.getMaterial() == IafItemRegistry.DEATHWORM_2_ARMOR_MATERIAL) {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_deathworm_red" + ".png";
        } else if (this.getMaterial() == IafItemRegistry.DEATHWORM_1_ARMOR_MATERIAL) {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_deathworm_white" + ".png";
        } else {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_deathworm_yellow" + ".png";
        }
    }
}
