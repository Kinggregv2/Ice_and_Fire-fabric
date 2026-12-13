package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import com.github.alexthe666.iceandfire.entity.EntityTideTrident;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class ItemTideTrident extends TridentItem {

    public ItemTideTrident() {
        // Port: getDefaultAttributeModifiers (12 damage, -2.9 speed) and the trident tool/weapon behaviour are components now;
        // 1.20.1 TridentItem#getEnchantmentValue was 1
        super(RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/.durability(400)
            .attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 12.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.9F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build())
            .component(DataComponents.TOOL, TridentItem.createToolProperties())
            .enchantable(1)
            .component(DataComponents.WEAPON, new Weapon(1)));
    }

    // Port: the BEWLR (RenderTideTridentItem) is a client "special" item model now, see
    // assets/iceandfire/items/tide_trident.json (type iceandfire:tide_trident)

    @Override
    public boolean releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof Player) {
            Player lvt_5_1_ = (Player) entityLiving;
            int lvt_6_1_ = this.getUseDuration(stack, entityLiving) - timeLeft;
            if (lvt_6_1_ >= 10) {
                // Port: riptide is data driven; its spin strength (1.5 + 0.75 per level) equals the old 3 * (1 + level) / 4
                float lvt_7_1_ = EnchantmentHelper.getTridentSpinAttackStrength(stack, lvt_5_1_);
                if (lvt_7_1_ <= 0 || lvt_5_1_.isInWaterOrRain()) {
                    // Port: the throw/riptide sound comes from the enchantment (trident_sound effect), riptide 1-3 as before
                    Holder<SoundEvent> sound = EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND).orElse(SoundEvents.TRIDENT_THROW);
                    if (!worldIn.isClientSide()) {
                        stack.hurtAndBreak(1, lvt_5_1_, entityLiving.getUsedItemHand());
                        // Fix: a trident that broke from this throw is empty; AbstractArrow#setPickupItemStack replaces an
                        // empty stack with a new full-durability tide trident, so throwing it would repair it
                        if (lvt_7_1_ == 0 && !stack.isEmpty()) {
                            EntityTideTrident lvt_8_1_ = new EntityTideTrident(worldIn, lvt_5_1_, stack);
                            lvt_8_1_.shootFromRotation(lvt_5_1_, lvt_5_1_.getXRot(), lvt_5_1_.getYRot(), 0.0F, 2.5F + lvt_7_1_ * 0.5F, 1.0F);
                            if (lvt_5_1_.getAbilities().instabuild) {
                                lvt_8_1_.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                            }

                            worldIn.addFreshEntity(lvt_8_1_);
                            worldIn.playSound(null, lvt_8_1_, sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                            if (!lvt_5_1_.getAbilities().instabuild) {
                                lvt_5_1_.getInventory().removeItem(stack);
                            }
                        }
                    }

                    lvt_5_1_.awardStat(Stats.ITEM_USED.get(this));
                    if (lvt_7_1_ > 0) {
                        float lvt_8_2_ = lvt_5_1_.getYRot();
                        float lvt_9_1_ = lvt_5_1_.getXRot();
                        float lvt_10_1_ = -Mth.sin(lvt_8_2_ * 0.017453292F) * Mth.cos(lvt_9_1_ * 0.017453292F);
                        float lvt_11_1_ = -Mth.sin(lvt_9_1_ * 0.017453292F);
                        float lvt_12_1_ = Mth.cos(lvt_8_2_ * 0.017453292F) * Mth.cos(lvt_9_1_ * 0.017453292F);
                        float lvt_13_1_ = Mth.sqrt(lvt_10_1_ * lvt_10_1_ + lvt_11_1_ * lvt_11_1_ + lvt_12_1_ * lvt_12_1_);
                        float lvt_14_1_ = lvt_7_1_;
                        lvt_10_1_ *= lvt_14_1_ / lvt_13_1_;
                        lvt_11_1_ *= lvt_14_1_ / lvt_13_1_;
                        lvt_12_1_ *= lvt_14_1_ / lvt_13_1_;
                        lvt_5_1_.push(lvt_10_1_, lvt_11_1_, lvt_12_1_);
                        lvt_5_1_.startAutoSpinAttack(20, 8.0F, stack);
                        if (lvt_5_1_.onGround()) {
                            float lvt_15_1_ = 1.1999999F;
                            lvt_5_1_.move(MoverType.SELF, new Vec3(0.0D, 1.1999999284744263D, 0.0D));
                        }

                        worldIn.playSound(null, lvt_5_1_, sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    // Port: canApplyAtEnchantingTable (trident enchantments + piercing) is data driven now: the tide trident has to be
    // in the minecraft:enchantable/trident item tag and in the supported items of minecraft:piercing.

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {

        tooltip.accept(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.iceandfire.tide_trident.desc_0").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.iceandfire.tide_trident.desc_1").withStyle(ChatFormatting.GRAY));
    }
}
