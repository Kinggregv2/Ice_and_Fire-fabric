package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Port: bridges the immediate-mode 1.20.1 render code (PoseStack + MultiBufferSource) to the deferred 26.3
 * {@link SubmitNodeCollector}.
 * <p>
 * The original render code is run with a fresh, identity based {@link PoseStack} ("local" pose stack) and this buffer
 * source. Everything written to {@link #getBuffer(RenderType)} is recorded relative to the pose the renderer received
 * from vanilla ("base" pose) and submitted as custom geometry by {@link #flush()}. Things that have to be submitted
 * through vanilla (items, blocks, entities, text) are submitted directly with the combined base * local pose.
 */
public class SubmitBufferSource implements MultiBufferSource {
    private final SubmitNodeCollector collector;
    private final @Nullable CameraRenderState camera;
    private final PoseStack.Pose basePose;
    private final int outlineColor;
    private final Map<RenderType, RecordedGeometry> buffers = new LinkedHashMap<>();

    public SubmitBufferSource(SubmitNodeCollector collector, PoseStack basePoseStack, @Nullable CameraRenderState camera, int outlineColor) {
        this.collector = collector;
        this.camera = camera;
        this.basePose = basePoseStack.last().copy();
        this.outlineColor = outlineColor;
    }

    public SubmitBufferSource(SubmitNodeCollector collector, PoseStack basePoseStack, @Nullable CameraRenderState camera) {
        this(collector, basePoseStack, camera, 0);
    }

    public SubmitNodeCollector collector() {
        return collector;
    }

    public @Nullable CameraRenderState camera() {
        return camera;
    }

    public int outlineColor() {
        return outlineColor;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return buffers.computeIfAbsent(renderType, rt -> new RecordedGeometry());
    }

    /**
     * Submits everything recorded so far (in the order the buffers were first requested).
     */
    public void flush() {
        PoseStack base = new PoseStack();
        base.last().set(basePose);
        for (Map.Entry<RenderType, RecordedGeometry> entry : buffers.entrySet()) {
            RecordedGeometry geometry = entry.getValue();
            if (geometry.isEmpty()) {
                continue;
            }
            RenderType type = entry.getKey();
            collector.submitCustomGeometry(base, type, geometry::replay);
            if (outlineColor != 0 && type.outline().isPresent()) {
                final int color = outlineColor;
                collector.submitCustomGeometry(base, type.outline().get(), (pose, buffer) -> geometry.replay(pose, buffer, color));
            }
        }
        buffers.clear();
    }

    /**
     * @return a pose stack holding base * local, for submitting things through vanilla.
     */
    public PoseStack worldPose(PoseStack local) {
        PoseStack stack = new PoseStack();
        stack.last().set(basePose);
        stack.last().mulPose(local.last().pose());
        // keep the normal matrix exact (mulPose recomputes it from the pose matrix)
        return stack;
    }

    // ---- helpers replacing direct vanilla calls of 1.20.1 ----

    /**
     * Port of {@code ItemRenderer#renderStatic(LivingEntity, ItemStack, ItemDisplayContext, boolean, PoseStack, MultiBufferSource, Level, int, int, int)}.
     */
    public void renderItem(@Nullable LivingEntity entity, ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack local, @Nullable Level level, int seed) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, entity, seed);
        state.submit(worldPose(local), collector, light, overlay, outlineColor);
    }

    /**
     * Port of {@code ItemRenderer#renderStatic(ItemStack, ItemDisplayContext, int, int, PoseStack, MultiBufferSource, Level, int)}.
     */
    public void renderItem(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack local, @Nullable Level level, int seed) {
        renderItem(null, stack, context, light, overlay, local, level, seed);
    }

    /**
     * Port of {@code BlockRenderDispatcher#renderSingleBlock(BlockState, PoseStack, MultiBufferSource, int, int)}.
     */
    public void renderBlock(BlockState blockState, PoseStack local, int light, int overlay) {
        BlockModelRenderState state = new BlockModelRenderState();
        new BlockModelResolver(Minecraft.getInstance().getModelManager()).update(state, blockState, BlockDisplayContext.create());
        state.submit(worldPose(local), collector, light, overlay, outlineColor);
    }

    /**
     * Port of {@code EntityRenderDispatcher#render(Entity, double, double, double, float, float, PoseStack, MultiBufferSource, int)}.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void renderEntity(Entity entity, double x, double y, double z, float partialTicks, PoseStack local, int light) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        net.minecraft.client.renderer.entity.EntityRenderer renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, partialTicks);
        state.lightCoords = light;
        PoseStack world = worldPose(local);
        world.translate(x, y, z);
        world.translate(renderer.getRenderOffset(state));
        CameraRenderState cam = camera != null ? camera : new CameraRenderState();
        renderer.submit(state, world, collector, cam);
    }

    /**
     * Port of {@code Font#drawInBatch(String, float, float, int, boolean, Matrix4f, MultiBufferSource, Font.DisplayMode, int, int)}.
     */
    public void drawText(Font font, String text, float x, float y, int color, boolean dropShadow, PoseStack local, Font.DisplayMode mode, int backgroundColor, int light) {
        drawText(font, Component.literal(text).getVisualOrderText(), x, y, color, dropShadow, local, mode, backgroundColor, light);
    }

    public void drawText(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow, PoseStack local, Font.DisplayMode mode, int backgroundColor, int light) {
        collector.submitText(worldPose(local), x, y, text, dropShadow, mode, light, color, backgroundColor, 0);
    }

    /**
     * Port of {@code Minecraft.getInstance().getItemRenderer().renderStatic(ItemStack, ItemDisplayContext, int, int, PoseStack, MultiBufferSource, Level, int)}.
     */
    public static void renderStatic(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack poseStack, MultiBufferSource buffer, @Nullable Level level, int seed) {
        ((SubmitBufferSource) buffer).renderItem(stack, context, light, overlay, poseStack, level, seed);
    }

    /**
     * Port of {@code Minecraft.getInstance().getBlockRenderer().renderSingleBlock(BlockState, PoseStack, MultiBufferSource, int, int)}.
     */
    public static void renderSingleBlock(BlockState state, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        ((SubmitBufferSource) buffer).renderBlock(state, poseStack, light, overlay);
    }

    /**
     * Port of {@code BlockEntityRenderDispatcher#renderItem(BlockEntity, PoseStack, MultiBufferSource, int, int)}.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void renderBlockEntity(net.minecraft.world.level.block.entity.BlockEntity blockEntity, PoseStack local, int light, int overlay) {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderer renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(blockEntity);
        if (renderer == null) {
            return;
        }
        net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState state = (net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState) renderer.createRenderState();
        renderer.extractRenderState(blockEntity, state, 0.0F, net.minecraft.world.phys.Vec3.ZERO, null);
        state.lightCoords = light;
        renderer.submit(state, worldPose(local), collector, camera != null ? camera : new CameraRenderState());
    }
}
