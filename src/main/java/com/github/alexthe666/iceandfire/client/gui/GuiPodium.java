package com.github.alexthe666.iceandfire.client.gui;

import com.github.alexthe666.iceandfire.inventory.ContainerPodium;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiPodium extends AbstractContainerScreen<ContainerPodium> {

    public static final Identifier PODUIM_TEXTURE = Identifier.parse("iceandfire:textures/gui/podium.png");

    public GuiPodium(ContainerPodium container, Inventory inv, Component name) {
        super(container, inv, name, 176, 133); // Port: imageHeight is final
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor pGuiGraphics, int x, int y) {
        if (menu != null) {
            String s = I18n.get("block.iceandfire.podium");
            pGuiGraphics.text(this.font, s, this.imageWidth / 2 - this.minecraft.font.width(s) / 2, 6, IafGuiUtil.textColor(4210752), false);
        }
        pGuiGraphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 96 + 2, IafGuiUtil.textColor(4210752), false);
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor pGuiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Port: the background is drawn by Screen#extractBackground
        super.extractRenderState(pGuiGraphics, mouseX, mouseY, partialTicks);
        // Port: tooltips are extracted by AbstractContainerScreen#extractRenderState
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor pGuiGraphics, int x, int y, float partialTicks) {
        super.extractBackground(pGuiGraphics, x, y, partialTicks); // Port: renderBg -> extractBackground (super draws the screen background)
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, PODUIM_TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

}