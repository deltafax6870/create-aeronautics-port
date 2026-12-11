package dev.ryanhcode.offroad.content.blocks.borehead_bearing;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import dev.simulated_team.simulated.port.SimKineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.client.render.CachedBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BoreheadBearingRenderer extends SimKineticBlockEntityRenderer<BoreheadBearingBlockEntity> {
    public BoreheadBearingRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final BoreheadBearingBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer,
                              final int light, final int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final BlockState state = be.getBlockState();

        final float time = dev.simulated_team.simulated.port.SimAnimation.renderTime(be.getLevel());
        final Direction.Axis rotationAxis = getRotationAxisOf(be);

        for (final Direction direction : Iterate.directionsInAxis(rotationAxis)) {
            final SimBuffer dirShaft = dev.simulated_team.simulated.port.SimPartials.partialFacing(AllPartialModels.SHAFT_HALF, state, direction);
            final float offset = getRotationOffsetForPosition(be, be.getBlockPos(), rotationAxis);

            float angle = 0;

            if (be.getSpeed() != 0) {
                angle = direction.getAxisDirection().getStep() * (time * be.getSpeed() * 3f / 10) % 360;
            }

            angle += offset;
            angle = angle / 180f * (float) Math.PI;
            kineticRotationTransform(dirShaft, be, rotationAxis, angle, light);
            dirShaft.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock()));
        }

        final Direction facing = state.getValue(BlockStateProperties.FACING);
        final SimBuffer bearingTop = dev.simulated_team.simulated.port.SimPartials.partial(AllPartialModels.BEARING_TOP, state);

        final float interpolatedAngle = be.getInterpolatedAngle(partialTicks - 1);
        kineticRotationTransform(bearingTop, be, facing.getAxis(), (float) (interpolatedAngle / 180 * Math.PI), light);

        if (facing.getAxis().isHorizontal()) {
            bearingTop.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing.getOpposite())), Direction.UP);
        }

        bearingTop.rotateCentered(AngleHelper.rad(-90 - AngleHelper.verticalAngle(facing)), Direction.EAST);
        bearingTop.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock()));
    }

    @Override
    protected BlockState getRenderedBlockState(final BoreheadBearingBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
