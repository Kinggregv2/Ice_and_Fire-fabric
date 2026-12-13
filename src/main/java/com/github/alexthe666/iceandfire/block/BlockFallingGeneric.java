package com.github.alexthe666.iceandfire.block;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class BlockFallingGeneric extends FallingBlock {
    public Item itemBlock;

/*    public BlockFallingGeneric(float hardness, float resistance, SoundType sound) {
        super(
            RegistrationContext.blockProps()
                .sound(sound)
                .strength(hardness, resistance)
        );
    }

    @SuppressWarnings("deprecation")
    public BlockFallingGeneric(float hardness, float resistance, SoundType sound, boolean slippery) {
        super(
            RegistrationContext.blockProps()
                .sound(sound)
                .strength(hardness, resistance)
                .friction(0.98F)
        );
    }*/

    public static BlockFallingGeneric builder(float hardness, float resistance, SoundType sound, MapColor color, NoteBlockInstrument instrument) {
        BlockBehaviour.Properties props = RegistrationContext.blockProps()
                .mapColor(color)
                .instrument(instrument)
                .sound(sound)
                .strength(hardness, resistance);
        return new BlockFallingGeneric(props);
    }

    public BlockFallingGeneric(BlockBehaviour.Properties props) {
        super(props);
    }


    public int getDustColor(BlockState blkst) {
        return -8356741;
    }

    // Port: getDustColor(state, level, pos) is abstract now; 1.20 FallingBlock returned this value by default (the
    // method above was never called)
    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return -16777216;
    }
}
