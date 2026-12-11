package dev.eriksonn.aeronautics.mixin.render.sodium;
import dev.eriksonn.aeronautics.port.LevititeSodiumMeshes;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(RenderSection.class)
public class SodiumRenderSectionMixin {
    @Inject(method = "retrievePendingBuildOutput", at = @At("RETURN"))
    private void aeronautics$acceptCustomLayers(CallbackInfoReturnable<ChunkBuildOutput> result) {
        if(result.getReturnValue()!=null)LevititeSodiumMeshes.accept((RenderSection)(Object)this,(LevititeSodiumMeshes.Result)result.getReturnValue());
    }
    @Inject(method = "delete", at = @At("HEAD"))
    private void aeronautics$disposeCustomLayers(CallbackInfo ci) { LevititeSodiumMeshes.remove((RenderSection)(Object)this); }
}
