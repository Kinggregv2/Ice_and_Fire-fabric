package com.github.alexthe666.iceandfire.client.render.compat;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Port: render state for the ported block entity renderers; the original render code runs at submit time.
 */
public class IafBlockEntityRenderState<T extends BlockEntity> extends BlockEntityRenderState {
    public T blockEntity;
    public float partialTick;
}
