package dev.eriksonn.aeronautics.mixin.render.sodium;

import dev.eriksonn.aeronautics.index.AeroTags;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sodium uses its own face culling; retain the same mineral boundaries as the native block path. */
@Mixin(AbstractBlockRenderContext.class)
public class SodiumLevititeCullingMixin {
    @Shadow protected BlockAndTintGetter level;
    @Shadow protected BlockPos pos;
    @Shadow protected BlockState state;
    @Inject(method="shouldDrawSide",at=@At("HEAD"),cancellable=true)
    private void aeronautics$mineralBoundary(Direction direction,CallbackInfoReturnable<Boolean> result) {
        if(direction==null)return;
        if(state.is(AeroTags.BlockTags.LEVITITE) != level.getBlockState(pos.relative(direction)).is(AeroTags.BlockTags.LEVITITE))
            result.setReturnValue(true);
    }
}
