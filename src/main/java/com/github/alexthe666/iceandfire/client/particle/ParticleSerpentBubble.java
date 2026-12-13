package com.github.alexthe666.iceandfire.client.particle;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ParticleSerpentBubble extends IafTextureParticle {
    private static final Identifier BUBBLE_TEXTURE = Identifier.parse("iceandfire:textures/particles/sea_serpent_bubble.png");

    public ParticleSerpentBubble(ClientLevel world, double x, double y, double z, double motX, double motY, double motZ, float size) {
        super(world, x, y, z, motX, motY, motZ);
        this.setPos(x, y, z);
        this.quadSize = 0.3F;
    }

    // Port: the part of the original render method that ran before the quad was built
    @Override
    protected void beforeExtract(float partialTicks) {
        if (age > this.getLifetime()) {
            this.remove();
        }
    }

    @Override
    protected Identifier getParticleTexture() {
        return BUBBLE_TEXTURE;
    }


    @Override
    protected int getLightCoords(float partialTick) {
        //If uncomment : BlockPos needs integers
//        BlockPos blockpos = new BlockPos(this.x, this.y, this.z);
        return 240;
    }

    public int getFXLayer() {
        return 3;
    }


}
