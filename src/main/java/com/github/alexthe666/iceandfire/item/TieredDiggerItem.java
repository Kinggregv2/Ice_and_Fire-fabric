package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import net.minecraft.world.item.Item;

/**
 * Port: replacement for the removed vanilla {@code DiggerItem} (pickaxe/axe/shovel/hoe). The caller applies the tool
 * stats with {@link Item.Properties#pickaxe}/{@code axe}/{@code shovel}/{@code hoe}.
 */
public class TieredDiggerItem extends Item implements ITieredItem {
    private final CustomToolMaterial tier;
    private final float attackDamageBaseline;

    public TieredDiggerItem(CustomToolMaterial tier, float attackDamageModifier, Item.Properties propertiesWithTool) {
        super(ITieredItem.applyTier(tier, propertiesWithTool));
        this.tier = tier;
        this.attackDamageBaseline = attackDamageModifier + tier.getAttackDamageBonus();
    }

    @Override
    public CustomToolMaterial getTier() {
        return tier;
    }

    public float getAttackDamage() {
        return this.attackDamageBaseline;
    }
}
