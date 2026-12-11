package dev.eriksonn.aeronautics.mixin.levitite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.eriksonn.aeronautics.port.LevititeDrawContext;
import dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager;
import dev.eriksonn.aeronautics.index.client.AeroRenderTypes;
import dev.ryanhcode.sable.port.SableNativeProgram;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.dispatcher.FancySubLevelRenderDispatcher;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep each accelerated sublevel's velocity and ghost passes bound to its actual generated program. */
@Mixin(FancySubLevelRenderDispatcher.class)
public class FancySubLevelRenderDispatcherMixin {
    @WrapMethod(method="renderSectionLayer")
    private void aeronautics$drawLayers(Iterable<ClientSubLevel> sublevels, RenderType type, SableNativeProgram shader,
            double x,double y,double z,Matrix4f view,Matrix4f projection,float partial,Operation<Void> original) {
        if(type!=AeroRenderTypes.levitite() && type!=AeroRenderTypes.levititeGhosts()) {
            original.call(sublevels,type,shader,x,y,z,view,projection,partial);return;
        }
        boolean ghosts=type==AeroRenderTypes.levititeGhosts();
        for(var sublevel:sublevels) {
            if(ghosts && !LevititeShaderManager.getInstance(sublevel).needsLayers())continue;
            int[] indices=ghosts?new int[]{1,-1}:new int[]{0};
            for(int layer:indices) {
                try(var scope=LevititeDrawContext.enter(sublevel,layer)) {
                    original.call(java.util.List.of(sublevel),type,shader,x,y,z,view,projection,partial);
                }catch(RuntimeException|Error failure){throw failure;}
                 catch(Exception failure){throw new IllegalStateException("Cannot restore accelerated Levitite draw",failure);}
            }
        }
    }
    @Inject(method="getDynamicProgram",at=@At("RETURN"))
    private void aeronautics$bindGeneratedProgram(SableNativeProgram source,CallbackInfoReturnable<ShaderProgram> result) {
        if(result.getReturnValue()!=null)LevititeDrawContext.useProgram(result.getReturnValue());
    }
}
