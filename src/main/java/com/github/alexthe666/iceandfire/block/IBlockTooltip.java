package com.github.alexthe666.iceandfire.block;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Port: {@code Block#appendHoverText} was removed in 1.21. Blocks that added a tooltip to their item implement this
 * interface and {@link IafBlockItem} forwards the item tooltip to them.
 */
public interface IBlockTooltip {
    void appendHoverText(ItemStack stack, @Nullable BlockGetter worldIn, List<Component> tooltip, TooltipFlag flagIn);
}
