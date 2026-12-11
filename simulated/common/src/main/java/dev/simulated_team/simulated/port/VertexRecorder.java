package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.function.Consumer;

/** CPU capture of complete vertices, frozen before deferred rendering begins. */
public final class VertexRecorder implements VertexConsumer {
    private static final int STRIDE = 12;
    private int[] data = new int[32 * STRIDE];
    private int size;
    private int current = -1;
    private boolean frozen;
    private void writable() {
        if (frozen) throw new IllegalStateException("Vertices cannot change after submission");
    }
    private void attribute() {
        writable();
        if (current < 0) throw new IllegalStateException("No vertex has been started");
    }
    @Override public VertexConsumer addVertex(float x, float y, float z) {
        writable();
        if (size + STRIDE > data.length) data = Arrays.copyOf(data, data.length * 2);
        current = size; size += STRIDE;
        data[current] = Float.floatToRawIntBits(x);
        data[current + 1] = Float.floatToRawIntBits(y);
        data[current + 2] = Float.floatToRawIntBits(z);
        data[current + 3] = -1;
        data[current + 9] = Float.floatToRawIntBits(1F);
        data[current + 11] = Float.floatToRawIntBits(1F);
        return this;
    }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
    }
    @Override public VertexConsumer setColor(int color) { attribute(); data[current + 3] = color; return this; }
    @Override public VertexConsumer setUv(float u, float v) {
        attribute(); data[current + 4] = Float.floatToRawIntBits(u); data[current + 5] = Float.floatToRawIntBits(v); return this;
    }
    @Override public VertexConsumer setUv1(int u, int v) { attribute(); data[current + 6] = (u & 65535) | v << 16; return this; }
    @Override public VertexConsumer setUv2(int u, int v) { attribute(); data[current + 7] = (u & 65535) | v << 16; return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) {
        attribute(); data[current + 8] = Float.floatToRawIntBits(x); data[current + 9] = Float.floatToRawIntBits(y);
        data[current + 10] = Float.floatToRawIntBits(z); return this;
    }
    @Override public VertexConsumer setLineWidth(float width) { attribute(); data[current + 11] = Float.floatToRawIntBits(width); return this; }
    public boolean isEmpty() { return size == 0; }
    public Consumer<VertexConsumer> freeze() {
        frozen = true;
        int[] vertices = data;
        int limit = size;
        return output -> {
            for (int i = 0; i < limit; i += STRIDE) {
                output.addVertex(Float.intBitsToFloat(vertices[i]), Float.intBitsToFloat(vertices[i + 1]), Float.intBitsToFloat(vertices[i + 2]),
                        vertices[i + 3], Float.intBitsToFloat(vertices[i + 4]), Float.intBitsToFloat(vertices[i + 5]), vertices[i + 6], vertices[i + 7],
                        Float.intBitsToFloat(vertices[i + 8]), Float.intBitsToFloat(vertices[i + 9]), Float.intBitsToFloat(vertices[i + 10]));
                output.setLineWidth(Float.intBitsToFloat(vertices[i + 11]));
            }
        };
    }
}
