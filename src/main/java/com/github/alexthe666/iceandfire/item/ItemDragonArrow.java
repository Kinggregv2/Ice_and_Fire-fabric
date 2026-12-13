package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.Nullable;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import com.github.alexthe666.iceandfire.entity.EntityDragonArrow;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public class ItemDragonArrow extends ArrowItem {
    public ItemDragonArrow() {
        super(RegistrationContext.itemProps());
    }

    @Override
    public AbstractArrow createArrow(final Level level, final ItemStack arrow, final LivingEntity shooter, final @Nullable ItemStack firedFromWeapon) {
        return new EntityDragonArrow(IafEntityRegistry.DRAGON_ARROW.get(), shooter, level);
    }

    // Port: Forge's IForgeItem#isInfinite is gone; EnchantmentAmmoUseMixin calls this from EnchantmentHelper#processAmmoUse
    public boolean isInfinite(final ItemStack arrow, final ItemStack bow, final Level level) {
        // Technically this would always return false - it's more a compat layer for Apotheosis' Endless Quiver enchantment
        boolean isInfinite = false; // Port: super.isInfinite(arrow, bow, player) was always false for subclasses

        if (!isInfinite) {
            isInfinite = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.INFINITY)
                .map(infinity -> EnchantmentHelper.getItemEnchantmentLevel(infinity, bow) > 0).orElse(false) && getClass() == ItemDragonArrow.class;
        }

        return isInfinite;
    }
}
