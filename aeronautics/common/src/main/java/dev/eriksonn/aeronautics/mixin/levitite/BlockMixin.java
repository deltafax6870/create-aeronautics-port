package dev.eriksonn.aeronautics.mixin.levitite;

import dev.eriksonn.aeronautics.index.AeroTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Levitite boundaries retain their overlay faces through the native occlusion cache. */
@Mixin(Block.class)
public class BlockMixin {
    @Inject(method="shouldRenderFace(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",at=@At("RETURN"),cancellable=true)
    private static void aeronautics$preserveBoundary(BlockGetter level,BlockPos pos,BlockState state,BlockState neighbor,
            Direction direction,CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && state.is(AeroTags.BlockTags.LEVITITE) != neighbor.is(AeroTags.BlockTags.LEVITITE))
            result.setReturnValue(true);
    }
}
