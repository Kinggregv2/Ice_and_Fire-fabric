package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port: 1.20.1 {@code net.minecraft.client.renderer.entity.layers.RenderLayer}.
 */
public abstract class RenderLayer<T extends Entity, M extends EntityModel<T>> {
    private final RenderLayerParent<T, M> renderer;

    public RenderLayer(RenderLayerParent<T, M> renderer) {
        this.renderer = renderer;
    }

    protected static <T extends LivingEntity> void coloredCutoutModelCopyLayerRender(EntityModel<T> parentModel, EntityModel<T> model, Identifier textureLocation, PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float partialTick, float red, float green, float blue) {
        if (!entity.isInvisible()) {
            parentModel.copyPropertiesTo(model);
            model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
            model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            renderColoredCutoutModel(model, textureLocation, poseStack, buffer, packedLight, entity, red, green, blue);
        }
    }

    protected static <T extends LivingEntity> void renderColoredCutoutModel(EntityModel<T> model, Identifier textureLocation, PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float red, float green, float blue) {
        VertexConsumer vertexconsumer = buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(textureLocation));
        model.renderToBuffer(poseStack, vertexconsumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), red, green, blue, 1.0F);
    }

    public M getParentModel() {
        return this.renderer.getModel();
    }

    protected Identifier getTextureLocation(T entity) {
        return this.renderer.getTextureLocation(entity);
    }

    public abstract void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch);
}
