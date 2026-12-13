package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.render.IafRenderStateKeys;
import com.github.alexthe666.iceandfire.event.ClientEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port: Forge RenderLivingEvent.Pre (cancel rendering of dragon riders) and RenderLivingEvent.Post (frozen state,
 * chains, cockatrice scepter beams) around the submission of living entities.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Shadow
    public abstract <S extends EntityRenderState> EntityRenderer<?, ? super S> getRenderer(S renderState);

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private <S extends EntityRenderState> void iceandfire$preRenderLiving(S renderState, CameraRenderState camera, double x, double y, double z, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci) {
        Entity entity = renderState.getData(IafRenderStateKeys.ENTITY);
        if (entity instanceof LivingEntity living && iceandfire$isLivingRenderer(renderState) && ClientEvents.INSTANCE.onPreRenderLiving(living)) {
            ci.cancel();
            return;
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player && iceandfire$isLivingRenderer(renderState)) {
            // RenderPlayerEvent.Pre
            Float partialTick = renderState.getData(IafRenderStateKeys.PARTIAL_TICK);
            Vec3 pos = this.getRenderer(renderState).getRenderOffset(renderState);
            poseStack.pushPose();
            poseStack.translate(x + pos.x(), y + pos.y(), z + pos.z());
            com.github.alexthe666.iceandfire.event.PlayerRenderEvents.INSTANCE.playerRender(player, partialTick == null ? 1.0F : partialTick, poseStack, submitNodeCollector, camera, renderState.lightCoords);
            poseStack.popPose();
        }
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private <S extends EntityRenderState> void iceandfire$postRenderLiving(S renderState, CameraRenderState camera, double x, double y, double z, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci) {
        Entity entity = renderState.getData(IafRenderStateKeys.ENTITY);
        if (entity instanceof LivingEntity living && iceandfire$isLivingRenderer(renderState)) {
            Float partialTick = renderState.getData(IafRenderStateKeys.PARTIAL_TICK);
            Vec3 pos = this.getRenderer(renderState).getRenderOffset(renderState);
            poseStack.pushPose();
            poseStack.translate(x + pos.x(), y + pos.y(), z + pos.z());
            ClientEvents.INSTANCE.onPostRenderLiving(living, partialTick == null ? 1.0F : partialTick, poseStack, submitNodeCollector, camera, renderState.lightCoords);
            poseStack.popPose();
        }
    }

    private <S extends EntityRenderState> boolean iceandfire$isLivingRenderer(S renderState) {
        EntityRenderer<?, ?> renderer = this.getRenderer(renderState);
        // RenderLivingEvent was fired by every LivingEntityRenderer (vanilla and Ice and Fire ones)
        return renderer instanceof LivingEntityRenderer || renderer instanceof com.github.alexthe666.iceandfire.client.render.compat.LivingEntityRenderer;
    }
}
