package dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.port.SimSafeBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.util.SimColors;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.client.render.CachedBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class RedstoneInductorRenderer extends SimSafeBlockEntityRenderer<RedstoneInductorBlockEntity> {

    public RedstoneInductorRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final RedstoneInductorBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final SimBuffer render = this.getOverlayBuffer(be).color(this.getColor(be, partialTicks)).light(light);
        final Direction facing = be.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        render.translate(0.5, 0, 0.5);
        render.rotateYDegrees(AngleHelper.horizontalAngle(facing));
        render.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.cutoutMovingBlock()));
    }

    protected int getColor(final RedstoneInductorBlockEntity te, final float partialTicks) {
        final float state = te.lerpedState.getValue(partialTicks);
        return SimColors.redstone(state / 15F);
    }

    protected SimBuffer getOverlayBuffer(final RedstoneInductorBlockEntity te) {
        return dev.simulated_team.simulated.port.SimPartials.partial(SimPartialModels.REDSTONE_INDUCTOR_INDICATOR, te.getBlockState());
    }
}
