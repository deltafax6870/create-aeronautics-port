package dev.simulated_team.simulated.content.blocks.swivel_bearing.link_block;

import dev.simulated_team.simulated.port.SimKineticBlockEntityRenderer;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingBlock;
import dev.simulated_team.simulated.index.SimPartialModels;
import net.createmod.catnip.api.client.render.CachedBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class SwivelBearingPlateBlockRenderer extends SimKineticBlockEntityRenderer<SwivelBearingPlateBlockEntity> {

    public SwivelBearingPlateBlockRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SimBuffer getRotatedModel(final SwivelBearingPlateBlockEntity be, final BlockState state) {
        return dev.simulated_team.simulated.port.SimPartials.partialFacing(SimPartialModels.SHAFT_SIXTEENTH, state, state.getValue(SwivelBearingBlock.FACING));
    }
}
