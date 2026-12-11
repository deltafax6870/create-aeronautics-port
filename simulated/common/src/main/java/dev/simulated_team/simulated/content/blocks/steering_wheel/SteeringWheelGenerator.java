package dev.simulated_team.simulated.content.blocks.steering_wheel;

import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlock;
import dev.simulated_team.simulated.port.data.NativeData.ConfiguredModel;
import dev.simulated_team.simulated.port.data.NativeData.Context;
import dev.simulated_team.simulated.port.data.NativeData.Provider;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import dev.simulated_team.simulated.port.data.NativeData.ModelFile;

public class SteeringWheelGenerator  {
    public <T extends Block> void generate(Context<Block, T> context, Provider provider) {
        provider.getVariantBuilder(context.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(getModel(context, provider, state))
                .rotationX(getXRotation(state)).rotationY(getYRotation(state)).build());
    }

    protected int getXRotation(final BlockState state) {
        return 0;
    }

    protected int getYRotation(final BlockState state) {
        return (int) state.getValue(ThresholdSwitchBlock.FACING).toYRot() + 180;
    }

    public <T extends Block> ModelFile getModel(final Context<Block, T> ctx, final Provider prov, final BlockState state) {
        return prov.models().getExistingFile(Simulated.path(state.getValue(
                SteeringWheelBlock.ON_FLOOR) ? "block/steering_wheel/block" : "block/steering_wheel/block_up"
        ));
    }
}
