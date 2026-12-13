package com.github.alexthe666.iceandfire.client.render.compat;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Port: render state used by all ported Ice and Fire entity renderers. Rendering is deferred in 26.3, the original
 * render code runs at submit time with the entity and the partial tick stored here.
 */
public class IafRenderState<T extends Entity> extends LivingEntityRenderState {
    public T entity;
    public float partialTick;
    public float entityYaw;
    public SubmitBufferSource prerecorded;
}
