package com.github.alexthe666.iceandfire.item;

import java.util.function.UnaryOperator;
import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import net.minecraft.world.item.Item;

/**
 * Port: replacement for the removed vanilla {@code SwordItem} (tier + attack damage). The sword stats are applied
 * with {@link Item.Properties#sword}; damage = attackDamageModifier + tier bonus, exactly like 1.20.1.
 */
public class TieredSwordItem extends Item implements ITieredItem {
    private final CustomToolMaterial tier;
    private final float attackDamage;

    public TieredSwordItem(CustomToolMaterial tier, int attackDamageModifier, float attackSpeedModifier, Item.Properties properties) {
        this(tier, attackDamageModifier, attackSpeedModifier, properties, UnaryOperator.identity());
    }

    /** @param afterSword changes applied after the sword components (e.g. a different {@code minecraft:weapon}) */
    public TieredSwordItem(CustomToolMaterial tier, int attackDamageModifier, float attackSpeedModifier, Item.Properties properties, UnaryOperator<Item.Properties> afterSword) {
        super(afterSword.apply(ITieredItem.applyTier(tier, properties.sword(tier.toToolMaterial(), attackDamageModifier, attackSpeedModifier))));
        this.tier = tier;
        this.attackDamage = (float) attackDamageModifier + tier.getAttackDamageBonus();
    }

    @Override
    public CustomToolMaterial getTier() {
        return tier;
    }

    public float getDamage() {
        return this.attackDamage;
    }
}
