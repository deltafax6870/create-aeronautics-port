package dev.eriksonn.aeronautics.mixin.render.sodium;

import dev.eriksonn.aeronautics.index.client.AeroRenderTypes;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.model.QuadViewImpl;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Preserve mineral materials that Sodium's packed vanilla-only enum cannot represent. */
@Mixin(MutableQuadViewImpl.class)
public abstract class SodiumMutableQuadMixin extends QuadViewImpl {
    @Unique private RenderType aeronautics$material;

    @Inject(method="setItemRenderType", at=@At("HEAD"))
    private void aeronautics$rememberMaterial(RenderType type, CallbackInfoReturnable<MutableQuadViewImpl> ci) {
        aeronautics$material = type == AeroRenderTypes.levitite() || type == AeroRenderTypes.levititeGhosts() ? type : null;
    }

    @Override public RenderType itemRenderType() {
        return aeronautics$material != null ? aeronautics$material : super.itemRenderType();
    }

    @Inject(method={"clear", "load"}, at=@At("HEAD"))
    private void aeronautics$clearMaterial(CallbackInfo ci) { aeronautics$material = null; }

    @Inject(method="copyFrom", at=@At("RETURN"))
    private void aeronautics$copyMaterial(QuadViewImpl source, CallbackInfoReturnable<MutableQuadViewImpl> ci) {
        RenderType type = source.itemRenderType();
        aeronautics$material = type == AeroRenderTypes.levitite() || type == AeroRenderTypes.levititeGhosts() ? type : null;
    }
}
