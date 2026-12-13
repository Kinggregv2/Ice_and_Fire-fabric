package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.citadel.server.item.CustomToolMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class DragonSteelTier {

    public static final TagKey<Block> DRAGONSTEEL_TIER_TAG = TagKey.create(Registries.BLOCK, Identifier.parse("iceandfire:needs_dragonsteel"));
    public static final CustomToolMaterial DRAGONSTEEL_TIER_FIRE = createTierWithRepairItem(() -> IafItemRegistry.DRAGONSTEEL_FIRE_INGOT.get(), "dragonsteel_tier_fire");
    public static final CustomToolMaterial DRAGONSTEEL_TIER_ICE = createTierWithRepairItem(() -> IafItemRegistry.DRAGONSTEEL_ICE_INGOT.get(), "dragonsteel_tier_ice");
    public static final CustomToolMaterial DRAGONSTEEL_TIER_LIGHTNING = createTierWithRepairItem(() -> IafItemRegistry.DRAGONSTEEL_LIGHTNING_INGOT.get(), "dragonsteel_tier_lightning");
    //FIXME: Probably shouldn't be called dragonsteel
    public static final CustomToolMaterial DRAGONSTEEL_TIER_DREAD_QUEEN = createTierWithRepairItem(null, "dragonsteel_tier_dread_queen");

    // Port: was TierSortingRegistry.registerTier(new ForgeTier(4, 8000, 10, 21, 10, DRAGONSTEEL_TIER_TAG, ingredient), id, List.of(Tiers.NETHERITE), List.of()).
    // Sorted after netherite with the (empty) needs_dragonsteel tag, it can harvest everything netherite can.
    private static CustomToolMaterial createTierWithRepairItem(Supplier<? extends net.minecraft.world.level.ItemLike> ingredient, String name) {
        CustomToolMaterial tier = new CustomToolMaterial(Identifier.fromNamespaceAndPath(IceAndFire.MODID, name).toString(), 4, 8000, 21, 10, 10) {
            @Override
            public TagKey<Block> getTag() {
                return DRAGONSTEEL_TIER_TAG;
            }

            @Override
            public TagKey<Block> getIncorrectBlocksForDrops() {
                return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
            }
        };
        if (ingredient != null) {
            tier.setRepairMaterial(ingredient);
        }
        return tier;
    }


}
