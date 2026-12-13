package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

// Port: TieredDiggerItem replaces the removed vanilla tool class; tool stats come from Item.Properties#shovel.
// getMaxDamage / getDefaultAttributeModifiers for dragonsteel are applied as item components (ITieredItem#applyTier).
public class ItemModShovel extends TieredDiggerItem implements DragonSteelOverrides<ItemModShovel> {

    public ItemModShovel(CustomToolMaterial toolmaterial) {
        super(toolmaterial, 1.5F, RegistrationContext.itemProps().shovel(toolmaterial.toToolMaterial(), 1.5F, -3.0F));
    }

    @Override
    @Deprecated
    public ItemAttributeModifiers bakeDragonsteel() {
        return DragonSteelOverrides.bakeModifiers(IafConfig.dragonsteelBaseDamage - 1F + 1.5F, -3.0);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        hurtEnemy(this, stack, target, attacker);
        super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        appendHoverText(getTier(), stack, context, tooltip, flagIn);
    }
}
