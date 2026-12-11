package dev.simulated_team.simulated.service;

import dev.simulated_team.simulated.port.data.NativeData.Context;
import dev.simulated_team.simulated.port.data.NativeData.Provider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftBlock;
import dev.simulated_team.simulated.content.blocks.util.AbstractDirectionalAxisBlock;
import dev.simulated_team.simulated.data.SimBlockStateGen;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface SimBlockStateService {

	SimBlockStateService INSTANCE = ServiceUtil.load(SimBlockStateService.class);

	<T extends Block> void genericModelBuilder(final Context<Block, T> ctx, final Provider prov, final Function<BlockState, SimBlockStateGen.XYHolder> xyGetter, final Function<BlockState, Object> modelGetter);

	<P extends Block> NonNullBiConsumer<Context<Block, P>, Provider> augerShaftGenerate(String name, boolean cog);

	<T extends Block> void directionalAxisBlock(Context<Block, T> ctx, Provider prov, BiFunction<BlockState, Boolean, Object> modelFunc);
}
