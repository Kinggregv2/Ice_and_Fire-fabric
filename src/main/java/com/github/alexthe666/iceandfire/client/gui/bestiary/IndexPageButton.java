package com.github.alexthe666.iceandfire.client.gui.bestiary;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.IceAndFire;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class IndexPageButton extends Button {

    public IndexPageButton(int x, int y, Component buttonText,
                           net.minecraft.client.gui.components.Button.OnPress butn) {
        super(x, y, 160, 32, buttonText, butn, DEFAULT_NARRATION);
        this.width = 160;
        this.height = 32;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor pGuiGraphics, int mouseX, int mouseY, float partial) {
        if (this.active) {
            Font font = IafConfig.useVanillaFont ? Minecraft.getInstance().font : (Font) IceAndFire.PROXY.getFontRenderer();
            boolean flag = isHoveredOrFocused();
            // Port: setColor(1, 1, 1, alpha) -> blit color
            pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.parse("iceandfire:textures/gui/bestiary/widgets.png"), this.getX(), this.getY(), 0, flag ? 32 : 0, this.width, this.height, 256, 256, net.minecraft.util.ARGB.colorFromFloat(this.alpha, 1.0F, 1.0F, 1.0F));
            // Port: Forge getFGColor (16777215 when active) and AbstractButton#renderString (centered message)
            int i = this.active ? 16777215 : 10526880;
            pGuiGraphics.centeredText(font, this.getMessage(), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, i | Mth.ceil(this.alpha * 255.0F) << 24);
        }
    }
}
