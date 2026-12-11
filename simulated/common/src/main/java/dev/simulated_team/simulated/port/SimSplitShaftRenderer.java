package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** Keeps split-shaft geometry and behaviors while routing subclass geometry to native submissions. */
public class SimSplitShaftRenderer extends SplitShaftRenderer {
    public SimSplitShaftRenderer(BlockEntityRendererProvider.Context context){super(context);}
    private static final class State extends BlockEntityRenderState {SplitShaftBlockEntity entity;float partial;}
    @Override public BlockEntityRenderState createRenderState(){return new State();}
    @Override public void extractRenderState(SplitShaftBlockEntity entity,BlockEntityRenderState state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay overlay){
        BlockEntityRenderState.extractBase(entity,state,overlay);var captured=(State)state;captured.entity=entity;captured.partial=partial;
    }
    @Override public void submit(BlockEntityRenderState state,PoseStack pose,SubmitNodeCollector output,CameraRenderState camera){
        var captured=(State)state;if(captured.entity==null||isInvalid(captured.entity))return;
        var buffers=new CapturedRenderBuffers();renderSafe(captured.entity,captured.partial,pose,(MultiBufferSource)buffers,state.lightCoords,OverlayTexture.NO_OVERLAY);buffers.submit(output);
    }
    @Override protected final void renderSafe(SplitShaftBlockEntity entity,float partial,PoseStack pose,net.createmod.catnip.impl.client.render.MultiBufferSource buffers,int light,int overlay){
        renderSafe(entity,partial,pose,(MultiBufferSource)buffers::getBuffer,light,overlay);
    }
    protected void renderSafe(SplitShaftBlockEntity entity,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        super.renderSafe(entity,partial,pose,(net.createmod.catnip.impl.client.render.MultiBufferSource)buffers::getBuffer,light,overlay);
    }
}
