package dev.eriksonn.aeronautics.mixin.render.sodium;
import dev.eriksonn.aeronautics.port.LevititeSodiumMeshes;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SodiumWorldRenderer.class)
public class SodiumWorldRendererMixin {
    @Inject(method = {"setLevel", "reload"}, at = @At("HEAD"))
    private void aeronautics$clearCustomGeometry(CallbackInfo ci) { LevititeSodiumMeshes.clear(); }
}
