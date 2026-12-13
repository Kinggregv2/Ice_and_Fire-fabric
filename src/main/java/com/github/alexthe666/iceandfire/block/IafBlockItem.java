package com.github.alexthe666.iceandfire.block;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Port: plain {@link BlockItem} that forwards the tooltip to blocks implementing {@link IBlockTooltip}
 * (1.20 BlockItem called {@code Block#appendHoverText}, which no longer exists).
 */
public class IafBlockItem extends BlockItem {
    public IafBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        if (this.getBlock() instanceof IBlockTooltip tooltipBlock) {
            List<Component> tooltip = new ArrayList<>();
            tooltipBlock.appendHoverText(stack, null, tooltip, flag);
            tooltip.forEach(builder);
        }
    }
}
