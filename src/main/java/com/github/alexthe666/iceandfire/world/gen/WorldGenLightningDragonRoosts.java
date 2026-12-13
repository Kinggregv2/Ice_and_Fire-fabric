package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import org.jetbrains.annotations.NotNull;

public class WorldGenLightningDragonRoosts extends WorldGenDragonRoosts {
    private static final Identifier DRAGON_CHEST = Identifier.fromNamespaceAndPath("iceandfire", "chest/lightning_dragon_roost");

    public WorldGenLightningDragonRoosts() {
        super(IafBlockRegistry.COPPER_PILE.get());
    }

    @Override
    protected EntityType<? extends EntityDragonBase> getDragonType() {
        return IafEntityRegistry.LIGHTNING_DRAGON.get();
    }

    @Override
    protected Identifier getRoostLootTable() {
        return DRAGON_CHEST;
    }

    @Override
    protected BlockState transform(final BlockState state) {
        Block block = null;

        if (state.is(Blocks.GRASS_BLOCK)) {
            block = IafBlockRegistry.CRACKLED_GRASS.get();
        } else if (state.is(Blocks.DIRT_PATH)) {
            block = IafBlockRegistry.CRACKLED_DIRT_PATH.get();
        } else if (state.is(ConventionalBlockTags.GRAVELS)) {
            block = IafBlockRegistry.CRACKLED_GRAVEL.get();
        } else if (state.is(BlockTags.DIRT)) {
            block = IafBlockRegistry.CRACKLED_DIRT.get();
        } else if (state.is(ConventionalBlockTags.STONES)) {
            block = IafBlockRegistry.CRACKLED_STONE.get();
        } else if (state.is(ConventionalBlockTags.COBBLESTONES)) {
            block = IafBlockRegistry.CRACKLED_COBBLESTONE.get();
        } else if (state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS)) {
            block = IafBlockRegistry.ASH.get();
        } else if (state.is(Blocks.SHORT_GRASS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.FLOWERS) || state.is(BlockTags.CROPS)) {
            block = Blocks.AIR;
        }

        if (block != null) {
            return block.defaultBlockState();
        }

        return state;
    }

    @Override
    protected void handleCustomGeneration(@NotNull final FeaturePlaceContext context, final BlockPos position, double distance) {
        if (distance > 0.05D && context.random().nextInt(800) == 0) {
            // FIXME
            new WorldGenRoostSpire().generate(context.level(), context.random(), getSurfacePosition(context.level(), position));
        }

        if (distance > 0.05D && context.random().nextInt(1000) == 0) {
            // FIXME
            new WorldGenRoostSpike(HORIZONTALS[context.random().nextInt(3)]).generate(context.level(), context.random(), getSurfacePosition(context.level(), position));
        }
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return IafWorldRegistry.LIGHTNING_DRAGON_ROOST.get();
    }
}
