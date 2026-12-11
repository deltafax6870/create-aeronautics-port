package dev.eriksonn.aeronautics.data;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import dev.simulated_team.simulated.port.data.NativeBlockStateGen;
import dev.simulated_team.simulated.port.data.NativeData.Context;
import dev.simulated_team.simulated.port.data.NativeData.Provider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class AeroBlockStateGen {
	public static <T extends Block> void directionalPoweredAxisBlockstate(final Context<Block, T> ctx, final Provider prov) {
		NativeBlockStateGen.directionalAxisBlock(ctx, prov, (blockState, vertical) -> prov.models()
				.getExistingFile(prov.modLoc("block/" + ctx.getName() + "/block_" + (vertical ? "vertical" : "horizontal") + (blockState.getValue(BlockStateProperties.POWERED) ? "_powered" : ""))));
	}
}
