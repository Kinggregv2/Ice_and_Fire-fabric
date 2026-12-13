package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/**
 * Port: keeps the 1.20.1 {@code EntityRenderer#render(Entity, float, float, PoseStack, MultiBufferSource, int)} shape
 * on top of the deferred 26.3 renderer. The original render code runs at submit time (see {@link SubmitBufferSource}).
 * Name tags and leashes are submitted by the vanilla super class, like {@code super.render(...)} did in 1.20.1.
 */
public abstract class EntityRenderer<T extends Entity> extends net.minecraft.client.renderer.entity.EntityRenderer<T, IafRenderState<T>> {

    protected EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public IafRenderState<T> createRenderState() {
        return new IafRenderState<>();
    }

    /**
     * When set, the render state records the geometry while it is extracted instead of at submit time. Used for GUI
     * entity rendering, where the original code changes the entity's rotations only around the render call.
     */
    public static final ThreadLocal<Boolean> EAGER = ThreadLocal.withInitial(() -> false);

    @Override
    public void extractRenderState(T entity, IafRenderState<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
        state.entityYaw = entity.getYRot(partialTicks);
        state.prerecorded = null;
        if (EAGER.get()) {
            SubmitBufferSource buffer = new SubmitBufferSource(state.outlineColor);
            // GUI entities are rendered full bright (GuiGraphicsExtractor#entity sets 15728880)
            this.render(entity, state.entityYaw, partialTicks, new PoseStack(), buffer, 15728880);
            state.prerecorded = buffer;
        }
    }

    @Override
    public void submit(IafRenderState<T> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.prerecorded != null) {
            state.prerecorded.flush(submitNodeCollector, poseStack, camera);
        } else if (state.entity != null) {
            SubmitBufferSource buffer = new SubmitBufferSource(state.outlineColor);
            this.render(state.entity, state.entityYaw, state.partialTick, new PoseStack(), buffer, state.lightCoords);
            buffer.flush(submitNodeCollector, poseStack, camera);
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    /**
     * The original 1.20.1 render method. {@code super.render(...)} calls end up here and do nothing: name tags are
     * submitted by {@link #submit}.
     */
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    }

    public abstract Identifier getTextureLocation(T entity);
}
