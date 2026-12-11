package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.catnip.api.client.render.SuperByteBuffer;
import net.createmod.catnip.api.client.render.SpriteShiftEntry;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Fluent transforms backed by the current buffer's native pose stack. Angles are radians. */
@SuppressWarnings("unchecked")
public final class SimBuffer implements SuperByteBuffer, dev.engine_room.flywheel.lib.transform.Transform<SimBuffer> {
    private final SuperByteBuffer buffer;
    public SimBuffer(SuperByteBuffer buffer) { this.buffer = buffer; }
    public static SimBuffer wrap(SuperByteBuffer buffer) { return buffer instanceof SimBuffer port ? port : new SimBuffer(buffer); }
    @Override public PoseStack getTransforms() { return buffer.getTransforms(); }
    @Override public boolean isEmpty() { return buffer.isEmpty(); }
    @Override public void renderInto(PoseStack pose, VertexConsumer vertices) { buffer.renderInto(pose, vertices); }
    @Override public SimBuffer reset() { buffer.reset(); return this; }
    @Override public SimBuffer color(int color) { buffer.color(color); return this; }
    @Override public SimBuffer color(int r, int g, int b, int a) { buffer.color(r, g, b, a); return this; }
    @Override public SimBuffer color(net.createmod.catnip.api.theme.Color color) { buffer.color(color); return this; }
    @Override public SimBuffer disableDiffuse() { buffer.disableDiffuse(); return this; }
    @Override public SimBuffer shiftUV(SpriteShiftEntry shift) { buffer.shiftUV(shift); return this; }
    @Override public SimBuffer shiftUVScrolling(SpriteShiftEntry shift, float u, float v) { buffer.shiftUVScrolling(shift, u, v); return this; }
    @Override public SimBuffer shiftUVtoSheet(SpriteShiftEntry shift, float u, float v, int size) { buffer.shiftUVtoSheet(shift, u, v, size); return this; }
    @Override public SimBuffer overlay(int overlay) { buffer.overlay(overlay); return this; }
    @Override public SimBuffer light(int light) { buffer.light(light); return this; }
    @Override public SimBuffer useLevelLight(BlockAndTintGetter level) { buffer.useLevelLight(level); return this; }
    @Override public SimBuffer useLevelLight(BlockAndTintGetter level, Matrix4f matrix) { buffer.useLevelLight(level, matrix); return this; }
    @Override public void delete() { buffer.delete(); }
    @Override public SimBuffer translate(float x, float y, float z) { getTransforms().translate(x, y, z); return this; }
    public SimBuffer translate(double x, double y, double z) { getTransforms().translate(x, y, z); return this; }
    public SimBuffer translate(Vec3 offset) { return translate(offset.x, offset.y, offset.z); }
    public SimBuffer translate(net.minecraft.core.Vec3i offset) { return translate(offset.getX(), offset.getY(), offset.getZ()); }
    public SimBuffer scale(double scale) { return scale((float) scale, (float) scale, (float) scale); }
    public SimBuffer scale(float x, float y, float z) { getTransforms().scale(x, y, z); return this; }
    public SimBuffer rotate(float radians, Direction axis) {
        getTransforms().mulPose(new Quaternionf().rotationAxis(radians, axis.getStepX(), axis.getStepY(), axis.getStepZ()));
        return this;
    }
    public SimBuffer rotateCentered(float radians, Direction axis) { return translate(0.5, 0.5, 0.5).rotate(radians, axis).translate(-0.5, -0.5, -0.5); }
    public SimBuffer center() { return translate(0.5, 0.5, 0.5); }
    public SimBuffer uncenter() { return translate(-0.5, -0.5, -0.5); }
    public SimBuffer rotateXCenteredDegrees(float degrees) { return rotateCentered((float) Math.toRadians(degrees), Direction.EAST); }
    public SimBuffer rotateYCenteredDegrees(float degrees) { return rotateCentered((float) Math.toRadians(degrees), Direction.UP); }
    public SimBuffer rotateZCenteredDegrees(float degrees) { return rotateCentered((float) Math.toRadians(degrees), Direction.SOUTH); }
    public SimBuffer transform(PoseStack transforms) { return dev.engine_room.flywheel.lib.transform.Transform.super.transform(transforms); }
    public SimBuffer rotateXDegrees(float degrees) { return rotateX((float) Math.toRadians(degrees)); }
    public SimBuffer rotateYDegrees(float degrees) { return rotateY((float) Math.toRadians(degrees)); }
    public SimBuffer rotateZDegrees(float degrees) { return rotateZ((float) Math.toRadians(degrees)); }
    public SimBuffer rotateX(float radians) { return rotate(radians, Direction.EAST); }
    public SimBuffer rotateY(float radians) { return rotate(radians, Direction.UP); }
    public SimBuffer rotateZ(float radians) { return rotate(radians, Direction.SOUTH); }
    public SimBuffer mulPose(org.joml.Matrix4fc matrix) { getTransforms().last().pose().mul(matrix); return this; }
    public SimBuffer mulNormal(org.joml.Matrix3fc matrix) { getTransforms().last().normal().mul(matrix); return this; }
    public static int maxLight(int first, int second) { return SuperByteBuffer.maxLight(first, second); }
    public SimBuffer rotate(org.joml.Quaternionfc rotation) { getTransforms().mulPose(rotation); return this; }
    public SimBuffer rotateCentered(org.joml.Quaternionfc rotation) {
        return translate(0.5, 0.5, 0.5).rotate(rotation).translate(-0.5, -0.5, -0.5);
    }
    public SimBuffer rotateCentered(Direction.Axis axis, float radians) {
        return rotateCentered(radians, Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE));
    }
    public SimBuffer rotateCentered(float radians, Direction.Axis axis) { return rotateCentered(axis, radians); }
}
