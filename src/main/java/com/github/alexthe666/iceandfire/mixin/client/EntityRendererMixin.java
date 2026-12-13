package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.render.IafRenderStateKeys;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port: remembers the entity (and partial tick) of every render state, so the Forge RenderLivingEvent handlers
 * (EntityRenderDispatcherMixin) still know which entity is rendered.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private void iceandfire$rememberEntity(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> cir) {
        EntityRenderState state = cir.getReturnValue();
        state.setData(IafRenderStateKeys.ENTITY, entity);
        state.setData(IafRenderStateKeys.PARTIAL_TICK, partialTicks);
    }
}
