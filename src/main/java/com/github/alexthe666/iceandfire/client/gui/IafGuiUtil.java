package com.github.alexthe666.iceandfire.client.gui;

import com.github.alexthe666.iceandfire.client.render.compat.EntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Port: GUI helpers for 1.20.1 APIs that changed shape in 26.3.
 */
public final class IafGuiUtil {
    private IafGuiUtil() {
    }

    /**
     * Port of 1.20.1 {@code InventoryScreen#renderEntityInInventory(GuiGraphics, int, int, int, Quaternionf, Quaternionf, LivingEntity)}:
     * the entity's feet are drawn at (x, y) with the given scale and rotation. 26.3 draws GUI entities as a picture in
     * picture inside a box; the box covers the screen and the entity is translated to (x, y).
     */
    public static void renderEntityInInventory(GuiGraphicsExtractor graphics, int x, int y, int scale, Quaternionf pose, @Nullable Quaternionf cameraOrientation, LivingEntity entity) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderState state;
        // the original renders immediately, while the entity has the rotations set by the caller
        EntityRenderer.EAGER.set(true);
        try {
            state = dispatcher.getRenderer(entity).createRenderState(entity, 1.0F);
        } finally {
            EntityRenderer.EAGER.set(false);
        }
        state.shadowPieces.clear();
        state.outlineColor = 0;
        int x0 = 0;
        int y0 = 0;
        int x1 = graphics.guiWidth();
        int y1 = graphics.guiHeight();
        float s = Math.max(scale, 0.0001F);
        Vector3f translation = new Vector3f((x - (x0 + x1) / 2.0F) / s, (y - (y0 + y1) / 2.0F) / s, 0.0F);
        graphics.entity(state, s, translation, pose, cameraOrientation, x0, y0, x1, y1);
    }

    /**
     * Port of 1.20.1 {@code InventoryScreen#renderEntityInInventoryFollowsMouse(GuiGraphics, int, int, int, float, float, LivingEntity)}.
     */
    public static void renderEntityInInventoryFollowsMouse(GuiGraphicsExtractor graphics, int x, int y, int scale, float mouseX, float mouseY, LivingEntity entity) {
        float f = (float) Math.atan(mouseX / 40.0F);
        float f1 = (float) Math.atan(mouseY / 40.0F);
        Quaternionf quaternionf = (new Quaternionf()).rotateZ((float) Math.PI);
        Quaternionf quaternionf1 = (new Quaternionf()).rotateX(f1 * 20.0F * ((float) Math.PI / 180F));
        quaternionf.mul(quaternionf1);
        float f2 = entity.yBodyRot;
        float f3 = entity.getYRot();
        float f4 = entity.getXRot();
        float f5 = entity.yHeadRotO;
        float f6 = entity.yHeadRot;
        entity.yBodyRot = 180.0F + f * 20.0F;
        entity.setYRot(180.0F + f * 40.0F);
        entity.setXRot(-f1 * 20.0F);
        entity.yHeadRot = entity.getYRot();
        entity.yHeadRotO = entity.getYRot();
        renderEntityInInventory(graphics, x, y, scale, quaternionf, quaternionf1, entity);
        entity.yBodyRot = f2;
        entity.setYRot(f3);
        entity.setXRot(f4);
        entity.yHeadRotO = f5;
        entity.yHeadRot = f6;
    }

    /**
     * Port: 1.20.1 text rendering made colors without alpha opaque (Font#adjustColor); 26.3 does not.
     */
    public static int textColor(int color) {
        return (color & 0xFC000000) == 0 ? color | 0xFF000000 : color;
    }
}
