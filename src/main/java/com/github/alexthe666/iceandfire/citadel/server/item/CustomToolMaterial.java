package com.github.alexthe666.iceandfire.citadel.server.item;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Port: {@code Tier} no longer exists. This class keeps the Citadel API (name, harvest level, durability, damage,
 * speed, enchantability, repair material) and converts itself to a 26.3 {@link ToolMaterial} for
 * {@code Item.Properties#sword/pickaxe/...}. The repair material is resolved lazily (like the original
 * {@code getRepairIngredient()} call) through a delayed {@code minecraft:repairable} component, see
 * {@link #applyRepairable(Item.Properties)}.
 */
public class CustomToolMaterial {
    /** Placeholder tag for the vanilla ToolMaterial record; the real repair items are set by {@link #applyRepairable}. */
    public static final TagKey<Item> NO_REPAIR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(IceAndFire.MODID, "internal/no_repair"));

    private final String name;
    private final int harvestLevel;
    private final int durability;
    private final float damage;
    private final float speed;
    private final int enchantability;
    private Function<HolderLookup.Provider, HolderSet<Item>> ingredient = null;

    public CustomToolMaterial(String name, int harvestLevel, int durability, float damage, float speed, int enchantability) {
        this.name = name;
        this.harvestLevel = harvestLevel;
        this.durability = durability;
        this.damage = damage;
        this.speed = speed;
        this.enchantability = enchantability;
    }

    public String getName() {
        return name;
    }

    public int getUses() {
        return durability;
    }

    public float getSpeed() {
        return speed;
    }

    public float getAttackDamageBonus() {
        return damage;
    }

    public int getLevel() {
        return harvestLevel;
    }

    public int getEnchantmentValue() {
        return enchantability;
    }

    /** Port: Forge {@code Tier#getTag()}; null for tiers sorted by their numeric level. */
    public @Nullable TagKey<Block> getTag() {
        return null;
    }

    /**
     * Port: the numeric harvest level is mapped to the vanilla "incorrect for" tags exactly like Forge's
     * TierSortingRegistry did for unsorted tiers (0 = wood/gold, 1 = stone, 2 = iron, 3 = diamond, 4+ = netherite).
     */
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return switch (harvestLevel) {
            case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case 3 -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
            default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        };
    }

    public ToolMaterial toToolMaterial() {
        return new ToolMaterial(getIncorrectBlocksForDrops(), getUses(), getSpeed(), getAttackDamageBonus(), Math.max(1, getEnchantmentValue()), NO_REPAIR);
        // Port: 26.3 rejects enchantability 0; items whose material had 0 drop the enchantable component (see ITieredItem.applyTier)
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

    /**
     * Sets the {@code minecraft:repairable} component once the registries are known (components are initialised
     * after registration). {@code beforeResolve} runs first, so repair materials may be assigned after registration.
     */
    public Item.Properties applyRepairable(Item.Properties properties, Runnable beforeResolve) {
        return properties.modifyComponent(DataComponents.REPAIRABLE, (old, registries, id) -> {
            beforeResolve.run();
            HolderSet<Item> set = getRepairIngredient(registries);
            return set == null ? null : new Repairable(set);
        });
    }
}
