package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.mixin.LivingEntitySwingAccessor;
import com.github.alexthe666.iceandfire.mixin.SwingStateAccessor;

import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.item.component.TooltipDisplay;
import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import com.github.alexthe666.iceandfire.enums.EnumTroll;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ItemTrollWeapon extends TieredSwordItem {

    public EnumTroll.Weapon weapon = EnumTroll.Weapon.AXE;

    public ItemTrollWeapon(EnumTroll.Weapon weapon) {
        super(IafItemRegistry.TROLL_WEAPON_TOOL_MATERIAL, 15, -3.5F, RegistrationContext.itemProps()/*.tab(IceAndFire.TAB_ITEMS)*/);
        this.weapon = weapon;
    }

    // Port: the BEWLR (RenderTrollWeapon) is a client "special" item model now, see
    // assets/iceandfire/items/troll_weapon_*.json (type iceandfire:troll_weapon)

    /**
     * Port: Forge IForgeItem#onLeftClickEntity (true cancels the attack). Called from a Fabric
     * AttackEntityCallback registered in {@link #registerCallbacks()}.
     */
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return player.getAttackStrengthScale(0) < 0.95 || player.getSwingAnimation(1.0F) != 0;
    }

    // Port: called from LivingEntitySwingMixin at the start of LivingEntity#swing (Forge's IForgeItem#onEntitySwing hook)
    public boolean onEntitySwing(LivingEntity LivingEntity, ItemStack stack) {
        if (LivingEntity instanceof Player) {
            Player player = (Player) LivingEntity;
            if (player.getAttackStrengthScale(0) < 1 && player.getSwingAnimation(1.0F) > 0) {
                return true;
            } else {
                // Port: player.swingTime = -1 -> negative SwingState ticks, which lets the next swing restart immediately
                ((SwingStateAccessor) ((LivingEntitySwingAccessor) player).iceandfire$getSwingState()).iceandfire$setTicks(-1);
            }
        }
        return false;
    }

    // Port: never called in 1.20.1 either (not an override); swingTime no longer exists
    public void onUpdate(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (entityIn instanceof Player && isSelected) {
            Player player = (Player) entityIn;
            if (player.getAttackStrengthScale(0) < 0.95 && player.getSwingAnimation(1.0F) > 0) {
                // player.swingTime--;
            }
        }
    }

    /** Port: hooks Forge's onLeftClickEntity; called from IafItemRegistry's static initializer. */
    public static void registerCallbacks() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ItemTrollWeapon weapon && weapon.onLeftClickEntity(stack, player, entity)) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        tooltip.accept(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
    }

}
