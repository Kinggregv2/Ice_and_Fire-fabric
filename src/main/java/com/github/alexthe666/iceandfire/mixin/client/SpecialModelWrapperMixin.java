package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.render.compat.IafSpecialItemRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: 1.20.1 item renderers (BlockEntityWithoutLevelRenderer#renderByItem) received the display context, 26.3
 * special model renderers do not; remember it while the special model extracts its argument.
 */
@Mixin(SpecialModelWrapper.class)
public class SpecialModelWrapperMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void iceandfire$captureDisplayContext(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, ClientLevel level, ItemOwner owner, int seed, CallbackInfo ci) {
        IafSpecialItemRenderer.CURRENT_CONTEXT.set(displayContext);
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void iceandfire$clearDisplayContext(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, ClientLevel level, ItemOwner owner, int seed, CallbackInfo ci) {
        IafSpecialItemRenderer.CURRENT_CONTEXT.set(ItemDisplayContext.NONE);
    }
}
