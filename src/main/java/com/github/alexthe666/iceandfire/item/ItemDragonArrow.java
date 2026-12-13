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

    // TODO(port): Forge IForgeItem#isInfinite no longer exists. In 26.3 Infinity is the data driven
    //  minecraft:infinity enchantment (ammo_use effect limited to minecraft:arrow), so the dragon arrow is not
    //  infinite yet. Needs a mixin (e.g. around EnchantmentHelper#processAmmoUse) calling this method.
    public boolean isInfinite(final ItemStack arrow, final ItemStack bow, final Player player) {
        // Technically this would always return false - it's more a compat layer for Apotheosis' Endless Quiver enchantment
        boolean isInfinite = false; // Port: super.isInfinite(arrow, bow, player) was always false for subclasses

        if (!isInfinite) {
            isInfinite = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.INFINITY)
                .map(infinity -> EnchantmentHelper.getItemEnchantmentLevel(infinity, bow) > 0).orElse(false) && getClass() == ItemDragonArrow.class;
        }

        return isInfinite;
    }
}
