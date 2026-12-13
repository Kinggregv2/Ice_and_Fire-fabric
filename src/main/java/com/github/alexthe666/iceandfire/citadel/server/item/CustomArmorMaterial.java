package com.github.alexthe666.iceandfire.citadel.server.item;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.ItemLike;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Port: {@code ArmorMaterial} is a record in 26.3 (durability multiplier, defense map, ...). This class keeps the
 * Citadel API including the per-type overridable getters and builds the {@code Item.Properties} for an armor piece
 * from them in {@link #applyArmorProperties}, so subclasses that override a getter keep their exact values.
 * The texture is now an equipment asset ({@code assets/<ns>/equipment/<asset>.json}).
 */
public class CustomArmorMaterial {
    private final String name;
    private final int durability;
    private final int[] damageReduction;
    private final int encantability;
    private final Holder<SoundEvent> sound;
    private final float toughness;
    private Function<HolderLookup.Provider, HolderSet<Item>> ingredient = null;
    public float knockbackResistance = 0.0F;
    private ResourceKey<EquipmentAsset> assetId;

    public CustomArmorMaterial(String name, int durability, int[] damageReduction, int encantability, Holder<SoundEvent> sound, float toughness, float knockbackResistance) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.encantability = encantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    public int getDurabilityForType(ArmorType slotIn) {
        return durability;
    }

    public int getDefenseForType(ArmorType slotIn) {
        return damageReduction[slotIn.ordinal()];
    }

    public int getEnchantmentValue() {
        return encantability;
    }

    public Holder<SoundEvent> getEquipSound() {
        return sound;
    }

    public @Nullable HolderSet<Item> getRepairIngredient(HolderLookup.Provider registries) {
        return ingredient == null ? null : ingredient.apply(registries);
    }

    public void setRepairMaterial(ItemLike item) {
        this.ingredient = registries -> HolderSet.direct(item.asItem().builtInRegistryHolder());
    }

    public void setRepairMaterial(Supplier<? extends ItemLike> item) {
        this.ingredient = registries -> HolderSet.direct(item.get().asItem().builtInRegistryHolder());
    }

    public void setRepairMaterial(TagKey<Item> tag) {
        this.ingredient = registries -> registries.lookupOrThrow(Registries.ITEM).getOrThrow(tag);
    }

    public String getName() {
        return name;
    }

    public float getToughness() {
        return toughness;
    }

    public float getKnockbackResistance() {
        return knockbackResistance;
    }

    /** Port: the equipment asset (armor layer textures) used by this material. */
    public CustomArmorMaterial setAssetId(Identifier asset) {
        this.assetId = ResourceKey.create(EquipmentAssets.ROOT_ID, asset);
        return this;
    }

    public CustomArmorMaterial setAssetId(String iceandfireAsset) {
        return setAssetId(Identifier.fromNamespaceAndPath(IceAndFire.MODID, iceandfireAsset));
    }

    public @Nullable ResourceKey<EquipmentAsset> getAssetId() {
        return assetId;
    }

    /** A vanilla record view of this material for one armor type (values of the overridable getters). */
    public ArmorMaterial toArmorMaterial(ArmorType type) {
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        for (ArmorType t : new ArmorType[]{ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}) {
            defense.put(t, getDefenseForType(t));
        }
        Holder<SoundEvent> equipSound = getEquipSound();
        return new ArmorMaterial(1, defense, getEnchantmentValue(), equipSound, getToughness(), getKnockbackResistance(),
            CustomToolMaterial.NO_REPAIR, assetId == null ? ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(IceAndFire.MODID, "none")) : assetId);
    }

    /**
     * Port of {@code new ArmorItem(material, type, properties)}: durability, armor/toughness/knockback attributes,
     * enchantability, equip sound, equipment asset and repair items.
     *
     * @param beforeResolve runs before the repair material is resolved (lets the registry assign repair materials lazily)
     */
    public Item.Properties applyArmorProperties(Item.Properties properties, ArmorType type, Runnable beforeResolve) {
        properties.humanoidArmor(toArmorMaterial(type), type);
        properties.durability(getDurabilityForType(type));
        // the getters may read config values: evaluate them again when the item components are built
        properties.modifyComponent(DataComponents.MAX_DAMAGE, (old, registries, id) -> getDurabilityForType(type));
        properties.modifyComponent(DataComponents.ATTRIBUTE_MODIFIERS, (old, registries, id) -> toArmorMaterial(type).createAttributes(type));
        return properties.modifyComponent(DataComponents.REPAIRABLE, (old, registries, id) -> {
            beforeResolve.run();
            HolderSet<Item> set = getRepairIngredient(registries);
            return set == null ? null : new Repairable(set);
        });
    }
}
