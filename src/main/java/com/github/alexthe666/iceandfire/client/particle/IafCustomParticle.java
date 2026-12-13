package com.github.alexthe666.iceandfire.client.particle;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.render.compat.MultiBufferSource;
import com.github.alexthe666.iceandfire.client.render.compat.RecordedGeometry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Port: base for the 1.20.1 particles with ParticleRenderType.CUSTOM that drew models in front of the camera
 * through their own buffer source (siren / ghost appearance). 26.3 renders particles per group: the
 * {@link #RENDER_TYPE} group records what {@link #render(MultiBufferSource, Camera, float)} draws at extraction time
 * and submits it as custom geometry (camera relative, like the original identity based PoseStack).
 */
public abstract class IafCustomParticle extends Particle {
    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType(IceAndFire.MODID + ":custom", "IAF");

    protected IafCustomParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected IafCustomParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
        super(level, x, y, z, xa, ya, za);
    }

    @Override
    public ParticleRenderType getGroup() {
        return RENDER_TYPE;
    }

    public abstract void render(MultiBufferSource buffer, Camera renderInfo, float partialTicks);

    public static class Group extends ParticleGroup<IafCustomParticle> {
        public Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
            Map<RenderType, RecordedGeometry> buffers = new LinkedHashMap<>();
            MultiBufferSource source = renderType -> buffers.computeIfAbsent(renderType, rt -> new RecordedGeometry());
            for (IafCustomParticle particle : this.particles) {
                particle.render(source, camera, partialTickTime);
            }
            List<Map.Entry<RenderType, RecordedGeometry>> entries = new ArrayList<>(buffers.entrySet());
            return (submitNodeCollector, cameraState) -> {
                PoseStack identity = new PoseStack();
                for (Map.Entry<RenderType, RecordedGeometry> entry : entries) {
                    if (!entry.getValue().isEmpty()) {
                        RecordedGeometry geometry = entry.getValue();
                        submitNodeCollector.submitCustomGeometry(identity, entry.getKey(), geometry::replay);
                    }
                }
            };
        }
    }
}
