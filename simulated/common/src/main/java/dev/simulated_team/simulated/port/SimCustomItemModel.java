package dev.simulated_team.simulated.port;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
public record SimCustomItemModel(BlockStateModel original) {
    public BlockStateModel getOriginalModel(){return original;}
}
