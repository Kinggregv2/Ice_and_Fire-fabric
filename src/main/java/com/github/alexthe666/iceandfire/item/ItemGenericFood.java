package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemGenericFood extends Item {
    private final int healAmount;
    private final float saturation;

    public ItemGenericFood(int amount, float saturation, boolean isWolfFood, boolean eatFast, boolean alwaysEdible) {
        super(RegistrationContext.itemProps().food(createFood(amount, saturation, isWolfFood, eatFast, alwaysEdible, null), createConsumable(eatFast, null)));
        this.healAmount = amount;
        this.saturation = saturation;
    }

    public ItemGenericFood(int amount, float saturation, boolean isWolfFood, boolean eatFast, boolean alwaysEdible, int stackSize) {
        super(RegistrationContext.itemProps().food(createFood(amount, saturation, isWolfFood, eatFast, alwaysEdible, null), createConsumable(eatFast, null)).stacksTo(stackSize));
        this.healAmount = amount;
        this.saturation = saturation;
    }

    /**
     * Port: FoodProperties only holds nutrition/saturation/always edible now. "meat" (wolf food) is the
     * minecraft:meat item tag, eating speed and effects are part of the consumable, see {@link #createConsumable}.
     */
    public static final FoodProperties createFood(int amount, float saturation, boolean isWolfFood, boolean eatFast, boolean alwaysEdible, MobEffectInstance potion) {
        FoodProperties.Builder builder = new FoodProperties.Builder();
        builder.nutrition(amount);
        builder.saturationModifier(saturation);
        if (alwaysEdible) {
            builder.alwaysEdible();
        }
        return builder.build();
    }

    /** Port: 1.20.1 fast food took 16 ticks instead of 32; the potion effect had a probability of 1. */
    public static Consumable createConsumable(boolean eatFast, MobEffectInstance potion) {
        Consumable.Builder builder = Consumables.defaultFood();
        if (eatFast) {
            builder.consumeSeconds(0.8F);
        }
        if (potion != null) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(potion), 1.0F));
        }
        return builder.build();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity LivingEntity) {
        this.onFoodEaten(stack, worldIn, LivingEntity);
        return super.finishUsingItem(stack, worldIn, LivingEntity);
    }

    public void onFoodEaten(ItemStack stack, Level worldIn, LivingEntity livingEntity) {
    }
}
