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

// Port: TieredDiggerItem replaces the removed vanilla tool class; tool stats come from Item.Properties#pickaxe.
// getMaxDamage / getDefaultAttributeModifiers for dragonsteel are applied as item components (ITieredItem#applyTier).
public class ItemModPickaxe extends TieredDiggerItem implements DragonSteelOverrides<ItemModPickaxe> {

    public ItemModPickaxe(CustomToolMaterial toolmaterial) {
        super(toolmaterial, 1, RegistrationContext.itemProps().pickaxe(toolmaterial.toToolMaterial(), 1, -2.8F));
    }

    @Override
    @Deprecated
    public ItemAttributeModifiers bakeDragonsteel() {
        return DragonSteelOverrides.bakeModifiers(IafConfig.dragonsteelBaseDamage - 1F + 1F, -2.8F);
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
