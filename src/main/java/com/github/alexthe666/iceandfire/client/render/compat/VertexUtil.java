package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * Port: helpers for 1.20.1 VertexConsumer methods that are gone in 26.3.
 */
public final class VertexUtil {
    private VertexUtil() {
    }

    /**
     * 1.20.1 {@code VertexConsumer#normal(Matrix3f, float, float, float)}.
     */
    public static VertexConsumer setNormal(VertexConsumer consumer, Matrix3f matrix, float x, float y, float z) {
        Vector3f vector3f = matrix.transform(new Vector3f(x, y, z));
        return consumer.setNormal(vector3f.x(), vector3f.y(), vector3f.z());
    }
}
