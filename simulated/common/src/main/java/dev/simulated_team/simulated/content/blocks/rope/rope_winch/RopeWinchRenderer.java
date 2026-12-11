package dev.simulated_team.simulated.content.blocks.rope.rope_winch;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import dev.simulated_team.simulated.port.SimSafeBlockEntityRenderer;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.RopeStrandRenderer;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.index.SimSpriteShifts;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SpriteShiftEntry;
import dev.simulated_team.simulated.port.SimBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

public class RopeWinchRenderer extends SimSafeBlockEntityRenderer<RopeWinchBlockEntity> {

    public RopeWinchRenderer(final BlockEntityRendererProvider.Context context) {

    }

    private static SimBuffer transform(final SimBuffer buffer, final BlockState state, final boolean axisDirectionMatters) {
        final Direction facing = state.getValue(FACING);

        final float zRotLast =
                axisDirectionMatters && (state.getValue(AXIS_ALONG_FIRST_COORDINATE) ^ facing.getAxis() == Direction.Axis.Z) ? 90
                        : 0;
        final float yRot = AngleHelper.horizontalAngle(facing) + (state.getValue(AXIS_ALONG_FIRST_COORDINATE) || facing.getAxis()
                != Direction.Axis.Y ? 0.0f : 90.0f);
        final float zRot = facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0;

        buffer.rotateCentered((float) ((zRot) / 180 * Math.PI), Direction.SOUTH);
        buffer.rotateCentered((float) ((yRot) / 180 * Math.PI), Direction.UP);
        buffer.rotateCentered((float) ((zRotLast) / 180 * Math.PI), Direction.SOUTH);
        return buffer;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public boolean shouldRender(final RopeWinchBlockEntity pBlockEntity, final Vec3 pCameraPos) {
        return true;
    }

    protected void renderSafe(final RopeWinchBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        dev.simulated_team.simulated.port.SimNativeItems.filtering(be, ms, buffer, light);
        this.renderComponents(be, partialTicks, ms, buffer, light, overlay);
    }

    protected void renderComponents(final RopeWinchBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        ms.pushPose();
        final VertexConsumer vb = buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock());

        final BlockState state = be.getBlockState();
        final SimBuffer shaft = dev.simulated_team.simulated.port.SimPartials.partial(SimPartialModels.ROPE_WINCH_SHAFT, state);
        final SimBuffer ropeCoil = dev.simulated_team.simulated.port.SimPartials.partial(SimPartialModels.ROPE_WINCH_ROPE_COIL, state);

        final Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
        final float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), axis);
        KineticBlockEntityRenderer.kineticRotationTransform(shaft, be, axis, angle, light);
        transform(shaft, state, true).renderInto(ms, vb);

        if (be.getRopeHolder().isAttached() || (be.isVirtual() && be.getRopeHolder().renderAttached)) {
            ropeCoil.light(light);

            final Direction facing = state.getValue(FACING);
            final float speed;

            if (facing == Direction.DOWN) {
                speed = facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 1.0f : -1.0f;
            } else {
                speed = facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE == (state.getValue(AXIS_ALONG_FIRST_COORDINATE)) ? 1.0f : -1.0f;
            }

            scrollCoil(ropeCoil, this.getCoilShift(), be.clientAngle.getValue(partialTicks), speed);

            transform(ropeCoil, state, true).renderInto(ms, vb);
        }
        ms.popPose();
        RopeStrandRenderer.render(be, be.getRopeHolder(), partialTicks, ms, buffer);
    }

    /** Preserve Create's wrapped half-sprite coil animation with the native two-axis UV API. */
    private static void scrollCoil(SimBuffer coil, SpriteShiftEntry shift, float angle, float speed) {
        if (angle == 0) return;
        float phase = angle * speed * .5f + 3f / 16f;
        float scroll = (float) (-phase - Math.floor(-2 * phase) * .5);
        float spriteHeight = shift.getTarget().getV1() - shift.getTarget().getV0();
        coil.shiftUVScrolling(shift, 0, scroll * spriteHeight);
    }

    protected SpriteShiftEntry getCoilShift() {
        return SimSpriteShifts.ROPE_WINCH_COIL;
    }
}
