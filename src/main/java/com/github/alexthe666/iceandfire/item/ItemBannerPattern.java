package com.github.alexthe666.iceandfire.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.entity.BannerPattern;

import java.util.function.Consumer;

/**
 * Port: {@code BannerPatternItem} was removed; banner pattern items are plain items with the
 * {@code minecraft:provides_banner_patterns} component. The 1.20.1 class also showed the pattern name
 * ({@code <description id>.desc}) in the tooltip, kept here.
 */
public class ItemBannerPattern extends Item {
    private final TagKey<BannerPattern> bannerPattern;

    public ItemBannerPattern(TagKey<BannerPattern> bannerPattern, Item.Properties properties) {
        super(properties.delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS, context -> context.getOrThrow(bannerPattern)));
        this.bannerPattern = bannerPattern;
    }

    public TagKey<BannerPattern> getBannerPattern() {
        return this.bannerPattern;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(this.getDisplayName().withStyle(ChatFormatting.GRAY));
    }

    public MutableComponent getDisplayName() {
        return Component.translatable(this.getDescriptionId() + ".desc");
    }
}
