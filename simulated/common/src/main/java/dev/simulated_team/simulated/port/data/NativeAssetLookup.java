package dev.simulated_team.simulated.port.data;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.Function;
import static dev.simulated_team.simulated.port.data.NativeData.*;
public final class NativeAssetLookup {
    private NativeAssetLookup(){}
    public static <T extends Block> ModelFile partialBaseModel(Context<Block,T> context,Provider provider,String... parts){
        String part=parts.length==0?"block":String.join("_",parts);
        return provider.models().getExistingFile(provider.modLoc("block/"+context.getName()+"/"+part));
    }
    public static <T extends Block> Function<BlockState,ModelFile> forPowered(Context<Block,T> context,Provider provider){
        return state->partialBaseModel(context,provider,state.getValue(BlockStateProperties.POWERED)?"block_powered":"block");
    }
    public static <I extends Item> NonNullBiConsumer<Context<Item,I>,Provider> itemModelWithPartials(){
        return (context,provider)->provider.withExistingParent(context.getName(),provider.modLoc("item/"+context.getName()+"/item"));
    }
}
