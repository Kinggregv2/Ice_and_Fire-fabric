package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;

/**
 * Port: the 1.20.1 {@code net.minecraft.client.model.EntityModel} (entity based instead of render state based).
 * 26.3 models are bound to render states; the Ice and Fire models keep their original entity based animation code,
 * so they extend this class instead.
 */
public abstract class EntityModel<T extends Entity> {
    protected final Function<Identifier, RenderType> renderType;
    public float attackTime;
    public boolean riding;
    public boolean young = true;

    protected EntityModel() {
        // Port: 1.20.1 default was RenderType::entityCutoutNoCull, which is RenderTypes::entityCutout in 26.3
        this(RenderTypes::entityCutout);
    }

    protected EntityModel(Function<Identifier, RenderType> renderType) {
        this.renderType = renderType;
    }

    public final RenderType renderType(Identifier location) {
        return this.renderType.apply(location);
    }

    public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
    }

    public void copyPropertiesTo(EntityModel<T> model) {
        model.attackTime = this.attackTime;
        model.riding = this.riding;
        model.young = this.young;
    }

    public abstract void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha);

    /**
     * 26.3 style overload (packed ARGB color).
     */
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, (color >>> 24) / 255.0F);
    }

    /**
     * 1.20.1 {@code VertexConsumer#color(float, float, float, float)} conversion.
     */
    public static int color(float red, float green, float blue, float alpha) {
        return ((int) (alpha * 255.0F) & 255) << 24 | ((int) (red * 255.0F) & 255) << 16 | ((int) (green * 255.0F) & 255) << 8 | ((int) (blue * 255.0F) & 255);
    }
}
