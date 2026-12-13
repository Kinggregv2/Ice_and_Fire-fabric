package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Port: a {@link VertexConsumer} that records vertices so they can be replayed later inside
 * {@code SubmitNodeCollector#submitCustomGeometry}. Positions and normals are stored relative to the pose that was
 * current when the geometry was submitted and are transformed by the replay pose.
 */
public class RecordedGeometry implements VertexConsumer {
    // x, y, z, u, v, nx, ny, nz, u3, v3, lineWidth
    private static final int FLOATS = 11;
    // color, overlay, light
    private static final int INTS = 3;
    private final FloatArrayList floats = new FloatArrayList();
    private final IntArrayList ints = new IntArrayList();
    private int count = 0;

    public boolean isEmpty() {
        return count == 0;
    }

    private int f(int index) {
        return (count - 1) * FLOATS + index;
    }

    private int i(int index) {
        return (count - 1) * INTS + index;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        count++;
        floats.add(x);
        floats.add(y);
        floats.add(z);
        for (int j = 3; j < FLOATS; j++) {
            floats.add(0.0F);
        }
        floats.set(f(10), 1.0F);
        ints.add(-1);
        ints.add(0);
        ints.add(0);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255));
    }

    @Override
    public VertexConsumer setColor(int color) {
        if (count > 0) ints.set(i(0), color);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        if (count > 0) {
            floats.set(f(3), u);
            floats.set(f(4), v);
        }
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        if (count > 0) ints.set(i(1), (u & 65535) | (v & 65535) << 16);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        if (count > 0) ints.set(i(2), (u & 65535) | (v & 65535) << 16);
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        if (count > 0) {
            floats.set(f(8), u);
            floats.set(f(9), v);
        }
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        if (count > 0) {
            floats.set(f(5), x);
            floats.set(f(6), y);
            floats.set(f(7), z);
        }
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        if (count > 0) floats.set(f(10), width);
        return this;
    }

    public void replay(PoseStack.Pose pose, VertexConsumer out) {
        replay(pose, out, 0);
    }

    /**
     * @param colorOverride when not 0 every vertex gets this color (used for the outline pass)
     */
    public void replay(PoseStack.Pose pose, VertexConsumer out, int colorOverride) {
        Matrix4f matrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        Vector3f pos = new Vector3f();
        Vector3f normal = new Vector3f();
        for (int v = 0; v < count; v++) {
            int fo = v * FLOATS;
            int io = v * INTS;
            matrix.transformPosition(floats.getFloat(fo), floats.getFloat(fo + 1), floats.getFloat(fo + 2), pos);
            normalMatrix.transform(floats.getFloat(fo + 5), floats.getFloat(fo + 6), floats.getFloat(fo + 7), normal);
            float len = normal.length();
            if (len > 0.0F) {
                normal.div(len);
            }
            out.addVertex(pos.x(), pos.y(), pos.z());
            out.setColor(colorOverride != 0 ? colorOverride : ints.getInt(io));
            out.setUv(floats.getFloat(fo + 3), floats.getFloat(fo + 4));
            out.setOverlay(ints.getInt(io + 1));
            out.setLight(ints.getInt(io + 2));
            out.setNormal(normal.x(), normal.y(), normal.z());
            out.setUv3(floats.getFloat(fo + 8), floats.getFloat(fo + 9));
            out.setLineWidth(floats.getFloat(fo + 10));
        }
    }
}
