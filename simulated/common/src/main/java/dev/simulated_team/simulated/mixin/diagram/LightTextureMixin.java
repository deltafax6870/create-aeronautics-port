package dev.simulated_team.simulated.mixin.diagram;

import com.mojang.blaze3d.textures.GpuTextureView;
import dev.simulated_team.simulated.port.DiagramLightmap;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies the borrowed diagram view only inside a render-thread lightmap scope. */
@Mixin(GameRenderer.class)
public abstract class LightTextureMixin {
    @Inject(method = {"lightmap", "levelLightmap"}, at = @At("HEAD"), cancellable = true)
    private void simulated$diagramLightmap(CallbackInfoReturnable<GpuTextureView> info) {
        var selected = DiagramLightmap.current();
        if(selected != null)info.setReturnValue(selected);
    }
}
