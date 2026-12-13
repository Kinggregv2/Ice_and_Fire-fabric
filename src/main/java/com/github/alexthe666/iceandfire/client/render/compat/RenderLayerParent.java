package com.github.alexthe666.iceandfire.client.render.compat;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/**
 * Port: 1.20.1 {@code net.minecraft.client.renderer.entity.RenderLayerParent}.
 */
public interface RenderLayerParent<T extends Entity, M extends EntityModel<T>> {
    M getModel();

    Identifier getTextureLocation(T entity);
}
