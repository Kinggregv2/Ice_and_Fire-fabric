package com.github.alexthe666.iceandfire.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Port: AbstractTexture#load(ResourceManager) became ReloadableTexture#loadContents; register it with
 * {@code TextureManager#registerAndLoad}. The image upload is done by the vanilla ReloadableTexture.
 */
public class ArrayLayeredTexture extends ReloadableTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> layeredTextureNames;

    public ArrayLayeredTexture(Identifier id, List<String> textureNames) {
        super(id);
        this.layeredTextureNames = textureNames;
    }

    @Override
    public @NotNull TextureContents loadContents(@NotNull ResourceManager manager) throws IOException {
        Iterator<String> iterator = this.layeredTextureNames.iterator();
        String s = iterator.next();
        Optional<Resource> iresource = manager.getResource(Identifier.parse(s));
        if (iresource.isPresent()) {
            try {
                NativeImage nativeimage = NativeImage.read(iresource.get().open());
                while (iterator.hasNext()) {
                    String s1 = iterator.next();
                    if (s1 != null) {
                        Optional<Resource> iresource1 = manager.getResource(Identifier.parse(s1));
                        NativeImage nativeimage1 = NativeImage.read(iresource1.get().open());
                        for (int i = 0; i < Math.min(nativeimage1.getHeight(), nativeimage.getHeight()); i++) {
                            for (int j = 0; j < Math.min(nativeimage1.getWidth(), nativeimage.getWidth()); j++) {
                                blendPixel(nativeimage, j, i, nativeimage1.getPixel(j, i));
                            }
                        }
                    }
                }
                return new TextureContents(nativeimage, null);
            } catch (IOException exception) {
                LOGGER.error("Couldn't load layered image", exception);
            }
        } else {
            LOGGER.error("Couldn't load layered image");
        }
        return TextureContents.createMissing();
    }

    /**
     * Port: 1.20.1 NativeImage#blendPixel (removed). The blend is the same for every color channel, so it works on the
     * ARGB values of 26.3 NativeImage#getPixel/setPixel.
     */
    private static void blendPixel(NativeImage image, int x, int y, int color) {
        int i = image.getPixel(x, y);
        float f = (float) (color >>> 24) / 255.0F;
        float f1 = (float) (color & 255) / 255.0F;
        float f2 = (float) (color >> 8 & 255) / 255.0F;
        float f3 = (float) (color >> 16 & 255) / 255.0F;
        float f4 = (float) (i >>> 24) / 255.0F;
        float f5 = (float) (i & 255) / 255.0F;
        float f6 = (float) (i >> 8 & 255) / 255.0F;
        float f7 = (float) (i >> 16 & 255) / 255.0F;
        float f8 = 1.0F - f;
        float f9 = f * f + f4 * f8;
        float f10 = f1 * f + f5 * f8;
        float f11 = f2 * f + f6 * f8;
        float f12 = f3 * f + f7 * f8;
        if (f9 > 1.0F) {
            f9 = 1.0F;
        }

        if (f10 > 1.0F) {
            f10 = 1.0F;
        }

        if (f11 > 1.0F) {
            f11 = 1.0F;
        }

        if (f12 > 1.0F) {
            f12 = 1.0F;
        }

        int j = (int) (f9 * 255.0F);
        int k = (int) (f10 * 255.0F);
        int l = (int) (f11 * 255.0F);
        int i1 = (int) (f12 * 255.0F);
        image.setPixel(x, y, (j & 255) << 24 | (i1 & 255) << 16 | (l & 255) << 8 | (k & 255));
    }
}
