package com.github.alexthe666.iceandfire.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import com.github.alexthe666.iceandfire.compat.forge.ItemNbt;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class ItemCyclopsEye extends Item {

    public ItemCyclopsEye() {
        super(RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/.durability(500));
    }

    // Port: Forge shouldCauseReequipAnimation -> FabricItem#allowComponentsUpdateAnimation
    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot equipmentSlot) {
        // Port: 1.20.1 only ticked player inventories and passed the compartment index / selected flag
        if (!LegacyInventoryTick.isTicked(entity)) {
            return;
        }
        int itemSlot = LegacyInventoryTick.itemSlot(entity, stack, equipmentSlot);
        boolean isSelected = LegacyInventoryTick.isSelected(equipmentSlot);
        if (ItemNbt.getTag(stack) == null) {
            ItemNbt.setTag(stack, new CompoundTag());
        } else {
            if (entity instanceof LivingEntity) {
                LivingEntity living = (LivingEntity) entity;
                if (living.getMainHandItem() == stack || living.getOffhandItem() == stack) {
                    double range = 15;
                    boolean inflictedDamage = false;
                    for (Mob LivingEntity : world.getEntitiesOfClass(Mob.class, new AABB(living.getX() - range, living.getY() - range, living.getZ() - range, living.getX() + range, living.getY() + range, living.getZ() + range))) {
                        if (!LivingEntity.is(living) && !LivingEntity.isAlliedTo(living) && (LivingEntity.getTarget() == living || LivingEntity.getLastHurtByMob() == living || LivingEntity instanceof Enemy)) {
                            LivingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 1));
                            inflictedDamage = true;
                        }
                    }
                    if (inflictedDamage) {
                        ItemNbt.update(stack, t -> t.putInt("HurtingTicks", t.getIntOr("HurtingTicks", 0) + 1));
                    }
                }
                if (ItemNbt.getTag(stack).getIntOr("HurtingTicks", 0) > 120) {
                    stack.hurtAndBreak(1, world, entity instanceof ServerPlayer serverPlayer ? serverPlayer : null, (p_220017_1_) -> {
                    });
                    ItemNbt.update(stack, t -> t.putInt("HurtingTicks", 0));
                }
            }

        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        tooltip.accept(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.iceandfire.cyclops_eye.desc_0").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.iceandfire.cyclops_eye.desc_1").withStyle(ChatFormatting.GRAY));
    }
}
