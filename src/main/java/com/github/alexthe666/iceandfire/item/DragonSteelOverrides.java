package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.entity.EntityTypes;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.function.Consumer;


public interface DragonSteelOverrides<T extends Item & ITieredItem> {

    /**
     * Kept for compatibility
     *
     * @deprecated use data pack overrides instead
     */
    @Deprecated
    ItemAttributeModifiers bakeDragonsteel();

    /**
     * Port: builds the main hand attack damage/speed modifiers of a dragonsteel tool (1.20.1: a Multimap with the
     * BASE_ATTACK_DAMAGE_UUID / BASE_ATTACK_SPEED_UUID modifiers).
     */
    static ItemAttributeModifiers bakeModifiers(double attackDamage, double attackSpeed) {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();
    }

    default float getAttackDamage(T item) {
        if (item instanceof TieredSwordItem) {
            return ((TieredSwordItem) item).getDamage();
        }
        if (item instanceof TieredDiggerItem) {
            return ((TieredDiggerItem) item).getAttackDamage();
        }
        return item.getTier().getAttackDamageBonus();
        //return item.getDamage(item.asItem().getDefaultInstance())
    }

    default boolean isDragonsteel(CustomToolMaterial tier) {
        return tier.getTag() == DragonSteelTier.DRAGONSTEEL_TIER_TAG;
    }

    default boolean isDragonsteelFire(CustomToolMaterial tier) {
        return tier == DragonSteelTier.DRAGONSTEEL_TIER_FIRE;
    }

    default boolean isDragonsteelIce(CustomToolMaterial tier) {
        return tier == DragonSteelTier.DRAGONSTEEL_TIER_ICE;
    }

    default boolean isDragonsteelLightning(CustomToolMaterial tier) {
        return tier == DragonSteelTier.DRAGONSTEEL_TIER_LIGHTNING;
    }

    default void hurtEnemy(T item, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Port: hurt() is server side only now (hurtServer); on the client it had no effect
        if (item.getTier() == IafItemRegistry.SILVER_TOOL_MATERIAL) {
            if (target.typeHolder().is(EntityTypeTags.UNDEAD)) {
                if (attacker.level() instanceof ServerLevel serverLevel)
                    target.hurtServer(serverLevel, attacker.level().damageSources().magic(), getAttackDamage(item) + 3.0F);
            }
        }

        if (item.getTier() == IafItemRegistry.MYRMEX_CHITIN_TOOL_MATERIAL) {
            if (!target.typeHolder().is(EntityTypeTags.ARTHROPOD)) {
                if (attacker.level() instanceof ServerLevel serverLevel)
                    target.hurtServer(serverLevel, attacker.level().damageSources().generic(), getAttackDamage(item) + 5.0F);
            }
            if (target instanceof EntityDeathWorm) {
                if (attacker.level() instanceof ServerLevel serverLevel)
                    target.hurtServer(serverLevel, attacker.level().damageSources().generic(), getAttackDamage(item) + 5.0F);
            }
        }
        if (isDragonsteelFire(item.getTier()) && IafConfig.dragonWeaponFireAbility) {
            target.igniteForSeconds(15);
            target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ(), attacker.damageSources().mobAttack(attacker), 0.0F);
        }
        if (isDragonsteelIce(item.getTier()) && IafConfig.dragonWeaponIceAbility) {
            EntityDataProvider.getCapability(target).ifPresent(data -> data.frozenData.setFrozen(target, 300));
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 300, 2));
            target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ(), attacker.damageSources().mobAttack(attacker), 0.0F);
        }
        if (isDragonsteelLightning(item.getTier()) && IafConfig.dragonWeaponLightningAbility) {
            boolean flag = true;
            if (attacker instanceof Player) {
                if (attacker.getSwingAnimation(1.0F) > 0.2) {
                    flag = false;
                }
            }
            if (!attacker.level().isClientSide() && flag) {
                LightningBolt lightningboltentity = EntityTypes.LIGHTNING_BOLT.create(target.level(), EntitySpawnReason.TRIGGERED);
                lightningboltentity.entityTags().add(ServerEvents.BOLT_DONT_DESTROY_LOOT);
                lightningboltentity.entityTags().add(attacker.getStringUUID());
                lightningboltentity.snapTo(target.position());
                if (!target.level().isClientSide()) {
                    target.level().addFreshEntity(lightningboltentity);
                }
            }
            target.knockback(1F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ(), attacker.damageSources().mobAttack(attacker), 0.0F);
        }

    }

    default void appendHoverText(CustomToolMaterial tier, ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (tier == IafItemRegistry.SILVER_TOOL_MATERIAL) {
            tooltip.accept(Component.translatable("silvertools.hurt").withStyle(ChatFormatting.GREEN));
        }
        if (tier == IafItemRegistry.MYRMEX_CHITIN_TOOL_MATERIAL) {
            tooltip.accept(Component.translatable("myrmextools.hurt").withStyle(ChatFormatting.GREEN));
        }
        if (isDragonsteelFire(tier) && IafConfig.dragonWeaponFireAbility) {
            tooltip.accept(Component.translatable("dragon_sword_fire.hurt2").withStyle(ChatFormatting.DARK_RED));
        }
        if (isDragonsteelIce(tier) && IafConfig.dragonWeaponIceAbility) {
            tooltip.accept(Component.translatable("dragon_sword_ice.hurt2").withStyle(ChatFormatting.AQUA));
        }
        if (isDragonsteelLightning(tier) && IafConfig.dragonWeaponLightningAbility) {
            tooltip.accept(Component.translatable("dragon_sword_lightning.hurt2").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
