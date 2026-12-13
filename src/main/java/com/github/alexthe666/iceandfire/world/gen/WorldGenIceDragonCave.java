package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.datagen.tags.IafBlockTags;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

public class WorldGenIceDragonCave extends WorldGenDragonCave {
    public static Identifier ICE_DRAGON_CHEST = Identifier.fromNamespaceAndPath(IceAndFire.MODID, "chest/ice_dragon_female_cave");
    public static Identifier ICE_DRAGON_CHEST_MALE = Identifier.fromNamespaceAndPath(IceAndFire.MODID, "chest/ice_dragon_male_cave");

    public WorldGenIceDragonCave() {
        DRAGON_CHEST = ICE_DRAGON_CHEST;
        DRAGON_MALE_CHEST = ICE_DRAGON_CHEST_MALE;
        CEILING_DECO = new WorldGenCaveStalactites(IafBlockRegistry.FROZEN_STONE.get(), 3);
        PALETTE_BLOCK1 = IafBlockRegistry.FROZEN_STONE.get().defaultBlockState();
        PALETTE_BLOCK2 = IafBlockRegistry.FROZEN_COBBLESTONE.get().defaultBlockState();
        TREASURE_PILE = IafBlockRegistry.SILVER_PILE.get().defaultBlockState();
        dragonTypeOreTag = IafBlockTags.ICE_DRAGON_CAVE_ORES;
    }

    @Override
    public EntityType<? extends EntityDragonBase> getDragonType() {
        return IafEntityRegistry.ICE_DRAGON.get();
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.ICE_DRAGON_CAVE.get();
    }
}
