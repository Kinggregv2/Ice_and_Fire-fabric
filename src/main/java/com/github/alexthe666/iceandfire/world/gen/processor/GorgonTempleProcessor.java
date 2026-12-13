package com.github.alexthe666.iceandfire.world.gen.processor;

import com.github.alexthe666.iceandfire.world.IafProcessors;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;

public class GorgonTempleProcessor implements StructureProcessor {

    public static final GorgonTempleProcessor INSTANCE = new GorgonTempleProcessor();
    public static final MapCodec<GorgonTempleProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    public GorgonTempleProcessor() {
    }

    @Override
    // Port: Forge's process(..., template) -> vanilla processBlock (the raw template block info is no longer passed, only its position)
    public StructureTemplate.StructureBlockInfo processBlock(@NotNull LevelReader worldReader, @NotNull BlockPos pos, @NotNull BlockPos pos2, @NotNull BlockPos templateRelativePos, StructureTemplate.StructureBlockInfo infoIn2, StructurePlaceSettings settings) {

        // Workaround for https://bugs.mojang.com/browse/MC-130584
        // Due to a hardcoded field in Templates, any waterloggable blocks in structures replacing water in the world will become waterlogged.
        // Idea of workaround is detect if we are placing a waterloggable block and if so, remove the water in the world instead.
        if (infoIn2.state().getBlock() instanceof SimpleWaterloggedBlock) {
            if (worldReader.getFluidState(infoIn2.pos()).is(FluidTags.WATER)) {
                ChunkPos currentChunk = ChunkPos.containing(infoIn2.pos());
                // Port: isMoving=false -> default update flags
                worldReader.getChunk(currentChunk.x(), currentChunk.z()).setBlockState(infoIn2.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        return infoIn2;
    }

    @Override
    public @NotNull MapCodec<? extends StructureProcessor> codec() {
        return IafProcessors.GORGONTEMPLEPROCESSOR.get();
    }
}
