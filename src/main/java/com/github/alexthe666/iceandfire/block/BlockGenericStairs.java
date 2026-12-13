package com.github.alexthe666.iceandfire.block;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BlockGenericStairs extends StairBlock {

    public BlockGenericStairs(BlockState modelState) {
        super(
            modelState,
            RegistrationContext.blockProps()
                .strength(20F)
        );
    }
}
