package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.item.ItemDragonArrow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: in 1.20.1 ItemDragonArrow#isInfinite made dragon bone arrows free with Infinity. 26.3's data driven
 * minecraft:infinity only matches minecraft:arrow, so ammo use is zeroed here for the dragon arrow instead.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentAmmoUseMixin {
    @Inject(method = "processAmmoUse", at = @At("RETURN"), cancellable = true)
    private static void iceandfire$dragonArrowInfinity(ServerLevel serverLevel, ItemStack weapon, ItemStack ammo, int amount, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() > 0 && ammo.getItem() instanceof ItemDragonArrow arrow) {
            if (arrow.isInfinite(ammo, weapon, serverLevel)) {
                cir.setReturnValue(0);
            }
        }
    }
}
