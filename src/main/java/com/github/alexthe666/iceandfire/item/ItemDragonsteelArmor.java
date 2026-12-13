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

import java.util.function.Consumer;

import static com.github.alexthe666.iceandfire.item.IafItemRegistry.DRAGONSTEEL_FIRE_ARMOR_MATERIAL;

public class ItemDragonsteelArmor extends IafArmorItem implements IProtectAgainstDragonItem {

    private final CustomArmorMaterial material;

    public ItemDragonsteelArmor(CustomArmorMaterial material, int renderIndex, ArmorType slot) {
        super(material, slot, RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/);
        this.material = material;
    }

    // Port: IClientItemExtensions#getHumanoidArmorModel moved to the client (Fabric ArmorRenderer):
    // boolean inner = armorSlot == EquipmentSlot.LEGS || armorSlot == EquipmentSlot.HEAD;
    // DRAGONSTEEL_FIRE_ARMOR_MATERIAL -> new ModelDragonsteelFireArmor(inner), DRAGONSTEEL_ICE_ARMOR_MATERIAL ->
    // new ModelDragonsteelIceArmor(inner), DRAGONSTEEL_LIGHTNING_ARMOR_MATERIAL -> new ModelDragonsteelLightningArmor(inner)

    // Port: the "workaround for armor attributes being registered before the config gets loaded"
    // (createAttributeMap / getOrUpdateAttributeMap / getMaxDamage overrides) is handled by
    // CustomArmorMaterial#applyArmorProperties, which evaluates DragonsteelArmorMaterial's config based getters
    // when the item components are built (after the config is loaded).

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        tooltip.accept(Component.translatable("item.dragonscales_armor.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getDefense() {
        if (this.material != null)
            return this.material.getDefenseForType(this.getType());
        return super.getDefense();
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (material == DRAGONSTEEL_FIRE_ARMOR_MATERIAL) {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_dragonsteel_fire" + ".png";
        } else if (material == IafItemRegistry.DRAGONSTEEL_ICE_ARMOR_MATERIAL) {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_dragonsteel_ice" + ".png";
        } else {
            return "iceandfire:textures/entity/equipment/" + (slot == EquipmentSlot.LEGS ? "humanoid_leggings/" : "humanoid/") + "armor_dragonsteel_lightning" + ".png";
        }
    }
}
