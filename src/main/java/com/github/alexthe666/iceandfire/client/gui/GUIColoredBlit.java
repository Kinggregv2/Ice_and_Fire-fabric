package com.github.alexthe666.iceandfire.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/**
 * Port: the 1.20.1 version drew with the texture bound by RenderSystem.setShaderTexture through the Tesselator;
 * 26.3 GUI rendering is extracted, so the texture is passed explicitly and the alpha becomes the blit color.
 */
public class GUIColoredBlit {
    public static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight, float alpha) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, uWidth, vHeight, textureWidth, textureHeight, ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F));
    }

    public static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, float alpha) {
        blit(graphics, texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight, alpha);
    }
}
