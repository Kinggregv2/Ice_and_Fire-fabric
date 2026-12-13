package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.citadel.server.item.CustomArmorMaterial;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import org.jspecify.annotations.Nullable;

public class ItemSilverArmor extends IafArmorItem {

    public ItemSilverArmor(CustomArmorMaterial material, ArmorType slot) {
        super(material, slot, RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/);
    }

    // Port: IClientItemExtensions#getHumanoidArmorModel moved to the client (Fabric ArmorRenderer):
    // return new ModelSilverArmor(armorSlot == EquipmentSlot.LEGS || armorSlot == EquipmentSlot.HEAD);

    @Override
    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "iceandfire:textures/models/armor/" + (slot == EquipmentSlot.LEGS ? "armor_silver_metal_layer_2" : "armor_silver_metal_layer_1") + ".png";
    }


}
