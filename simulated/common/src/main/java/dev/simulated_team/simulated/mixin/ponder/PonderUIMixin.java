package dev.simulated_team.simulated.mixin.ponder;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.mixin_interface.ponder.PonderSceneExtension;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderer;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderState;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shadow animation belongs to the native picture-in-picture renderer, after scene extraction. */
@Mixin(PonderSceneRenderer.class)
public class PonderUIMixin {
    @ModifyConstant(method="renderScene",constant=@Constant(intValue=0x66000000,ordinal=0))
    private int simulated$shadowAlpha(int color,PonderSceneRenderState state,PoseStack pose,SubmitNodeStorage collector) {
        int alpha=(int)((color>>>24)*((PonderSceneExtension)state.scene()).simulated$getBasePlateAnimationTimer(state.partialTicks()));
        return alpha<<24 | color&0x00FFFFFF;
    }
    @Inject(method="renderScene",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",ordinal=1,shift=At.Shift.AFTER))
    private void simulated$shadowOffset(PonderSceneRenderState state,PoseStack pose,SubmitNodeStorage collector,CallbackInfo ci) {
        var offset=((PonderSceneExtension)state.scene()).simulated$getShadowOffset(state.partialTicks());
        pose.translate(offset.x,offset.y,offset.z);
    }
}
