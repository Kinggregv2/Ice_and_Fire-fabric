package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port: 1.20.1 {@code BlockEntityWithoutLevelRenderer} (Forge item renderer). Rendered through
 * {@link IafSpecialItemRenderer}, a 26.3 special item model renderer.
 */
public abstract class BlockEntityWithoutLevelRenderer {
    public BlockEntityWithoutLevelRenderer() {
    }

    public BlockEntityWithoutLevelRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher dispatcher, net.minecraft.client.model.geom.EntityModelSet modelSet) {
    }

    public abstract void renderByItem(ItemStack stack, ItemDisplayContext type, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay);
}
