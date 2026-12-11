package dev.eriksonn.aeronautics.mixin.levitite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.eriksonn.aeronautics.port.LevititeDrawContext;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderer;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderState;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;

/** Tutorial previews show the base mineral without leaking the world velocity shader into the GUI. */
@Mixin(PonderSceneRenderer.class)
public class PonderUIMixin {
    @WrapMethod(method="renderScene")
    private void aeronautics$previewWithoutVelocity(PonderSceneRenderState state,PoseStack pose,SubmitNodeStorage collector,Operation<Void> original) {
        try(var scope=LevititeDrawContext.suppress()) { original.call(state,pose,collector); }
        catch(RuntimeException|Error failure){throw failure;}
        catch(Exception failure){throw new IllegalStateException("Cannot restore tutorial rendering state",failure);}
    }
}
