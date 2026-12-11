package dev.simulated_team.simulated.port.data;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.*;
import static dev.simulated_team.simulated.port.data.NativeData.*;
/** Explicit state selectors replacing removed data-generation helper APIs. */
public final class NativeBlockStateGen {
    private NativeBlockStateGen(){}
    public static <T extends Block> void simpleBlock(Context<Block,T> context,Provider provider,Function<BlockState,ModelFile> models){
        provider.getVariantBuilder(context.get()).forAllStates(s->new ConfiguredModel[]{new ConfiguredModel(models.apply(s))});
    }
    public static <T extends Block> void axisBlock(Context<Block,T> context,Provider provider,Function<BlockState,ModelFile> models){
        provider.getVariantBuilder(context.get()).forAllStates(s->{var axis=s.getValue(BlockStateProperties.AXIS);return ConfiguredModel.builder().modelFile(models.apply(s)).rotationX(axis==Direction.Axis.Y?0:90).rotationY(axis==Direction.Axis.X?90:0).build();});
    }
    public static <T extends Block> void directionalAxisBlock(Context<Block,T> context,Provider provider,BiFunction<BlockState,Boolean,ModelFile> models){
        provider.getVariantBuilder(context.get()).forAllStates(s->{
            var direction=s.getValue(BlockStateProperties.FACING);
            boolean along=s.getValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
            boolean vertical=direction.getAxis().isHorizontal()&&(direction.getAxis()==Direction.Axis.X)==along;
            int x=direction==Direction.DOWN?270:direction==Direction.UP?90:0;
            int y=direction.getAxis().isVertical()?(along?0:90):(int)direction.toYRot();
            return ConfiguredModel.builder().modelFile(models.apply(s,vertical)).rotationX(x).rotationY(y).build();
        });
    }
    public static <T extends Block> NonNullBiConsumer<Context<Block,T>,Provider> directionalAxisBlockProvider(){
        return (context,provider)->directionalAxisBlock(context,provider,(state,vertical)->provider.models().getExistingFile(provider.modLoc("block/"+context.getName()+"/block_"+(vertical?"vertical":"horizontal"))));
    }
    public static <T extends Block> NonNullBiConsumer<Context<Block,T>,Provider> directionalBlockProvider(boolean authored){
        return (context,provider)->provider.directionalBlock(context.get(),authored?NativeAssetLookup.partialBaseModel(context,provider):provider.models().cubeAll(context.getName(),provider.modLoc("block/"+context.getName())));
    }
    public static <T extends Block> NonNullBiConsumer<Context<Block,T>,Provider> horizontalBlockProvider(boolean authored){
        return (context,provider)->provider.horizontalBlock(context.get(),authored?NativeAssetLookup.partialBaseModel(context,provider):provider.models().cubeAll(context.getName(),provider.modLoc("block/"+context.getName())));
    }
    public static <T extends Block> NonNullBiConsumer<Context<Block,T>,Provider> horizontalAxisBlockProvider(boolean authored){
        return (context,provider)->provider.getVariantBuilder(context.get()).forAllStates(s->ConfiguredModel.builder().modelFile(authored?NativeAssetLookup.partialBaseModel(context,provider):provider.models().cubeAll(context.getName(),provider.modLoc("block/"+context.getName()))).rotationY(s.getValue(BlockStateProperties.HORIZONTAL_AXIS)==Direction.Axis.X?90:0).build());
    }
}
