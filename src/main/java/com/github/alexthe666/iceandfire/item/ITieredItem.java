package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * Port: replacement for the removed vanilla {@code TieredItem}.
 */
public interface ITieredItem {
    CustomToolMaterial getTier();

    /**
     * Repair items (resolved lazily, see {@link IafItemRegistry#setRepairMaterials()}) and the dragonsteel overrides
     * ({@code getMaxDamage} / {@code getDefaultAttributeModifiers} in 1.20.1), which read the config when the item
     * components are built.
     */
    static Item.Properties applyTier(CustomToolMaterial tier, Item.Properties properties) {
        tier.applyRepairable(properties, IafItemRegistry::setRepairMaterials);
        if (tier.getEnchantmentValue() <= 0) {
            // Port: enchantability 0 meant "not enchantable at the table" in 1.20.1; 26.3 expresses that by having no enchantable component
            properties.component(DataComponents.ENCHANTABLE, null);
        }
        if (tier.getTag() == DragonSteelTier.DRAGONSTEEL_TIER_TAG) {
            properties.modifyComponent(DataComponents.MAX_DAMAGE, (old, registries, id) -> {
                Item item = BuiltInRegistries.ITEM.getValue(id);
                return item instanceof DragonSteelOverrides<?> ? IafConfig.dragonsteelBaseDurability : old;
            });
            properties.modifyComponent(DataComponents.ATTRIBUTE_MODIFIERS, (old, registries, id) -> {
                Item item = BuiltInRegistries.ITEM.getValue(id);
                return item instanceof DragonSteelOverrides<?> overrides ? overrides.bakeDragonsteel() : old;
            });
        }
        return properties;
    }
}
