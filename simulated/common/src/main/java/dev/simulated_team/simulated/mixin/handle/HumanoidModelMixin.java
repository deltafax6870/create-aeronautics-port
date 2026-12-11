package dev.simulated_team.simulated.mixin.handle;

import dev.simulated_team.simulated.content.blocks.handle.PlayerHoldingHandleRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apply only the handle state captured during entity extraction; no live entity is retained. */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",at=@At("RETURN"))
    private void simulated$handlePose(HumanoidRenderState state,CallbackInfo ci) {
        if(state.getRenderDataOrDefault(PlayerHoldingHandleRenderer.HOLDING_HANDLE,false))
            PlayerHoldingHandleRenderer.applyHangingPose((HumanoidModel<?>)(Object)this);
    }
}
