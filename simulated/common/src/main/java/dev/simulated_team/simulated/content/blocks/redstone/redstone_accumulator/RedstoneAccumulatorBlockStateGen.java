package dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator;

import dev.simulated_team.simulated.port.data.NativeData.Context;
import dev.simulated_team.simulated.port.data.NativeData.Provider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import dev.simulated_team.simulated.port.data.NativeData.ConfiguredModel;
import dev.simulated_team.simulated.port.data.NativeData.ModelFile;
import dev.simulated_team.simulated.port.data.NativeData.Multipart;

public class RedstoneAccumulatorBlockStateGen {
    public static ConfiguredModel.Builder rotateHorizontal(final Direction direction, final ConfiguredModel.Builder builder) {
        final int angleOffset = 0;
        builder.rotationY(((int) direction.toYRot() + angleOffset) % 360);
        return builder;
    }

    public static <P extends Block> NonNullBiConsumer<Context<Block, P>, Provider> generate() {
        return (ctx, prov) -> {
            final ModelFile backOff = sub(prov, "block_back_off");
            final ModelFile backOn = sub(prov, "block_back_on");
            final ModelFile front = sub(prov, "block_front");
            final ModelFile middleOff = sub(prov, "block_middle_off");
            final ModelFile middleOn = sub(prov, "block_middle_on");
            final ModelFile torchOff = sub(prov, "torch_off");
            final ModelFile torchOn = sub(prov, "torch_on");

            final Multipart builder = prov.getMultipartBuilder(ctx.get());

            for (final BlockState state : ctx.get().getStateDefinition().getPossibleStates()) {
                final Direction facing = state.getValue(RedstoneAccumulatorBlock.FACING);
                final boolean powered = state.getValue(RedstoneAccumulatorBlock.POWERED);
                final boolean sidePowered = state.getValue(RedstoneAccumulatorBlock.SIDE_POWERED);
                final boolean powering = state.getValue(RedstoneAccumulatorBlock.POWERING);

                final int yRot = ((int) facing.getOpposite().toYRot());

                builder.part()
                        .modelFile(front)
                        .rotationY(yRot)
                        .addModel()
                        .condition(RedstoneAccumulatorBlock.FACING, facing)
                        .end().part()

                        .modelFile(powered ? backOn : backOff)
                        .rotationY(yRot)
                        .addModel()
                        .condition(RedstoneAccumulatorBlock.POWERED, powered)
                        .condition(RedstoneAccumulatorBlock.FACING, facing)
                        .end().part()

                        .modelFile(sidePowered ? middleOn : middleOff)
                        .rotationY(yRot)
                        .addModel()
                        .condition(RedstoneAccumulatorBlock.SIDE_POWERED, sidePowered)
                        .condition(RedstoneAccumulatorBlock.FACING, facing)
                        .end().part()

                        .modelFile(powering ? torchOn : torchOff)
                        .rotationY(yRot)
                        .addModel()
                        .condition(RedstoneAccumulatorBlock.POWERING, powering)
                        .condition(RedstoneAccumulatorBlock.FACING, facing)
                        .end();
            }
        };
    }

    private static ModelFile sub(final Provider p, final String suffix) {
        return p.models().getExistingFile(Simulated.path("block/redstone_accumulator/" + suffix));
    }
}
