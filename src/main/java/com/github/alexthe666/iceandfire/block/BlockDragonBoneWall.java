package com.github.alexthe666.iceandfire.block;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public class BlockDragonBoneWall extends WallBlock implements IDragonProof {

    public BlockDragonBoneWall(BlockBehaviour.Properties props) {
        // Port: the bone block's "immovable" is now a property and would be copied; the wall stayed pushable in 1.20
        super(props.pushReaction(PushReaction.PUSH_PULL));
    }
}
