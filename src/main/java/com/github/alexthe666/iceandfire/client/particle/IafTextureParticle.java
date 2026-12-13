package com.github.alexthe666.iceandfire.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

/**
 * Port: the Ice and Fire particles were 1.20.1 TextureSheetParticles with a CUSTOM render type that drew one camera
 * facing quad with their own (non atlas) texture through the Tesselator. In 26.3 a {@link SingleQuadParticle.Layer}
 * can point at any texture, so each texture gets its own translucent particle layer and the quad is built by vanilla
 * with the same corners, size, color, light and UVs (u mirrored: u0 = 1, u1 = 0, like the original vertices).
 * The code that ran in the original render method before the quad was built runs in {@link #beforeExtract(float)}.
 */
public abstract class IafTextureParticle extends SingleQuadParticle {
    private static final Function<Identifier, Layer> LAYERS = Util.memoize(texture -> new Layer(true, texture, RenderPipelines.TRANSLUCENT_PARTICLE));

    protected IafTextureParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, null);
    }

    protected IafTextureParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
        super(level, x, y, z, xa, ya, za, null);
    }

    protected abstract Identifier getParticleTexture();

    protected void beforeExtract(float partialTicks) {
    }

    @Override
    public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTickTime) {
        this.beforeExtract(partialTickTime);
        super.extract(particleTypeRenderState, camera, partialTickTime);
    }

    @Override
    protected Layer getLayer() {
        return LAYERS.apply(this.getParticleTexture());
    }

    @Override
    protected float getU0() {
        return 1.0F;
    }

    @Override
    protected float getU1() {
        return 0.0F;
    }

    @Override
    protected float getV0() {
        return 0.0F;
    }

    @Override
    protected float getV1() {
        return 1.0F;
    }
}
