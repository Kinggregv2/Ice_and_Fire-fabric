package com.github.alexthe666.iceandfire.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.github.alexthe666.iceandfire.client.model.ModelTideTrident;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import com.github.alexthe666.iceandfire.client.render.compat.BlockEntityWithoutLevelRenderer;
import com.github.alexthe666.iceandfire.client.render.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RenderTideTridentItem extends BlockEntityWithoutLevelRenderer {
    private static final ModelTideTrident MODEL = new ModelTideTrident();

    public RenderTideTridentItem(BlockEntityRenderDispatcher p_172550_, EntityModelSet p_172551_) {
        super(p_172550_, p_172551_);
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext type, PoseStack stackIn, @NotNull MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        stackIn.translate(0.5F, 0.5f, 0.5f);
        if (type == ItemDisplayContext.GUI || type == ItemDisplayContext.FIXED || type == ItemDisplayContext.NONE || type == ItemDisplayContext.GROUND) {
            ItemStack tridentInventory = new ItemStack(IafItemRegistry.TIDE_TRIDENT_INVENTORY.get());
            if (stack.isEnchanted()) {
                // Port: enchantments are a data component
                tridentInventory.set(net.minecraft.core.component.DataComponents.ENCHANTMENTS, stack.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS));
            }
            com.github.alexthe666.iceandfire.client.render.compat.SubmitBufferSource.renderStatic(tridentInventory, type, type == ItemDisplayContext.GROUND ? combinedLightIn : 240, combinedOverlayIn, stackIn, bufferIn, Minecraft.getInstance().level, 0);
        } else {
            stackIn.pushPose();
            stackIn.translate(0, 0.2F, -0.15F);
            if (type.firstPerson()) {
                stackIn.translate(type == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.3F : 0.3F, 0.2F, -0.2F);
            } else {
                stackIn.translate(0, 0.6F, 0.0F);
            }
            stackIn.rotate(Axis.XP.rotationDegrees(160.0F));
            // Port: ItemRenderer.getFoilBufferDirect -> the glint is part of the 26.3 render type
            VertexConsumer glintVertexBuilder = bufferIn.getBuffer(stack.hasFoil() ? RenderTypes.itemCutoutGlint(RenderTideTrident.TRIDENT) : RenderTypes.entityCutout(RenderTideTrident.TRIDENT));
            MODEL.renderToBuffer(stackIn,
                glintVertexBuilder, combinedLightIn,
                combinedOverlayIn, 1.0F, 1.0F, 1.0F, 1.0F);
            stackIn.popPose();
        }

    }

}
