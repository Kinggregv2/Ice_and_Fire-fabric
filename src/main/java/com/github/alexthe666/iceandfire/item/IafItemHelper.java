package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Port helpers for vanilla methods whose signature changed.
 */
public final class IafItemHelper {
    private IafItemHelper() {
    }

    /**
     * Port: {@code LivingEntity#knockback(double, double, double)} needs a damage source (only used for events) and
     * damage since 1.21; a generic source and 0 damage keep the old behaviour.
     */
    public static void knockback(LivingEntity target, double strength, double x, double z) {
        target.knockback(strength, x, z, target.damageSources().generic(), 0.0F);
    }

    /**
     * Port: enchantments are data driven; {@code EnchantmentHelper.getItemEnchantmentLevel(Enchantments.X, stack)}
     * needs the registry holder, looked up through the entity's level.
     */
    public static int getEnchantmentLevel(Entity entity, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        return entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
            .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    /** Port: {@code IafItemHelper.entityTypeByString(id)} was removed. */
    public static Optional<EntityType<?>> entityTypeByString(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(key);
    }
}
