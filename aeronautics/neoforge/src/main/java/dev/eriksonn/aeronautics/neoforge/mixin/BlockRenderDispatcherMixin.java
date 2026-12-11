package dev.eriksonn.aeronautics.neoforge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import dev.eriksonn.aeronautics.port.LevititeModel;
import org.spongepowered.asm.mixin.Mixin;

/** Native breaking submissions retain the slight expansion around the Levitite overlay. */
@Mixin(SubmitNodeCollection.class)
public class BlockRenderDispatcherMixin {
    @WrapMethod(method = "submitBreakingBlockModel")
    private void aeronautics$expandCracks(PoseStack pose, BlockStateModel model, long seed, int progress, Operation<Void> original) {
        if (!(model instanceof LevititeModel levitite)) { original.call(pose, model, seed, progress); return; }
        pose.pushPose();
        try { pose.translate(-.0001, -.0001, -.0001); pose.scale(1.0002f, 1.0002f, 1.0002f); original.call(pose, levitite.base(), seed, progress); }
        finally { pose.popPose(); }
    }
}
