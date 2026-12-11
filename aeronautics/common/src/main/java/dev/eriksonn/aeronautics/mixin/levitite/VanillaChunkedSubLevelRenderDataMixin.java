package dev.eriksonn.aeronautics.mixin.levitite;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager;
import dev.eriksonn.aeronautics.index.client.AeroRenderTypes;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.vanilla.VanillaChunkedSubLevelRenderData;
import net.minecraft.client.renderer.rendertype.RenderType;
import dev.ryanhcode.sable.port.SableNativeProgram;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(VanillaChunkedSubLevelRenderData.class)
public class VanillaChunkedSubLevelRenderDataMixin {

    @Final
    @Shadow
    private ClientSubLevel subLevel;

    @WrapMethod(method = "renderChunkedSubLevel")
    public void renderChunkedSubLevel(final RenderType layer,
                                      final SableNativeProgram shader,
                                      final Matrix4f modelView,
                                      final double camX,
                                      final double camY,
                                      final double camZ,
                                      final Operation<Void> original) {
        if (layer != AeroRenderTypes.levitite() && layer != AeroRenderTypes.levititeGhosts()) {
            original.call(layer, shader, modelView, camX, camY, camZ); return;
        }
        var manager = LevititeShaderManager.getInstance(this.subLevel);
        if (layer == AeroRenderTypes.levititeGhosts() && !manager.needsLayers()) return;
        int[] indices = layer == AeroRenderTypes.levititeGhosts() ? new int[]{1, -1} : new int[]{0};
        for (int index : indices) {
            try (var context = dev.eriksonn.aeronautics.port.LevititeDrawContext.enter(this.subLevel, index)) {
                original.call(layer, shader, modelView, camX, camY, camZ);
            } catch (RuntimeException | Error failure) { throw failure; }
              catch (Exception failure) { throw new IllegalStateException("Cannot restore Levitite draw context", failure); }
        }
    }
}
