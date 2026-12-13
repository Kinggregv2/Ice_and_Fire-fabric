package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Port: keeps the 1.20.1 {@code BlockEntityRenderer#render(T, float, PoseStack, MultiBufferSource, int, int)} shape on
 * top of the deferred 26.3 block entity renderer.
 */
public interface BlockEntityRenderer<T extends BlockEntity> extends net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T, IafBlockEntityRenderState<T>> {

    void render(T blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay);

    @Override
    default IafBlockEntityRenderState<T> createRenderState() {
        return new IafBlockEntityRenderState<>();
    }

    @Override
    default void extractRenderState(T blockEntity, IafBlockEntityRenderState<T> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    default void submit(IafBlockEntityRenderState<T> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.blockEntity == null) {
            return;
        }
        SubmitBufferSource buffer = new SubmitBufferSource(submitNodeCollector, poseStack, camera);
        this.render(state.blockEntity, state.partialTick, new PoseStack(), buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.flush();
    }
}
