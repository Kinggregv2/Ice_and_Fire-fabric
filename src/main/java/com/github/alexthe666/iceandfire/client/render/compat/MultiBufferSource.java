package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Port: {@code net.minecraft.client.renderer.MultiBufferSource} no longer exists in 26.3 (rendering is deferred through
 * {@link net.minecraft.client.renderer.SubmitNodeCollector}). The original Ice and Fire render code is written against
 * this interface; {@link SubmitBufferSource} records what it writes and submits it as custom geometry.
 */
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType renderType);
}
