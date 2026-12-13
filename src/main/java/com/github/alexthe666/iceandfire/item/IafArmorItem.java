package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.citadel.server.item.CustomArmorMaterial;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import org.jspecify.annotations.Nullable;

/**
 * Port: replacement for the removed vanilla {@code ArmorItem}. Stats are applied as components
 * ({@link CustomArmorMaterial#applyArmorProperties}); the layer texture comes from the material's equipment asset.
 * {@link #getArmorTexture} keeps the original (Forge) texture choice for the client armor renderers.
 */
public class IafArmorItem extends Item {
    protected final CustomArmorMaterial material;
    protected final ArmorType type;

    public IafArmorItem(CustomArmorMaterial material, ArmorType type, Item.Properties properties) {
        super(material.applyArmorProperties(properties, type, IafItemRegistry::setRepairMaterials));
        this.material = material;
        this.type = type;
    }

    public CustomArmorMaterial getMaterial() {
        return this.material;
    }

    public ArmorType getType() {
        return this.type;
    }

    public EquipmentSlot getEquipmentSlot() {
        return this.type.getSlot();
    }

    public int getDefense() {
        return this.material.getDefenseForType(this.type);
    }

    public float getToughness() {
        return this.material.getToughness();
    }

    /**
     * Port: was {@code IForgeItem#getArmorTexture}. No longer called by vanilla (the equipment asset is used); kept so
     * custom armor renderers can use the original texture.
     */
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return null;
    }
}
