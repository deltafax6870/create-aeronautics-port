package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public abstract class SimSafeBlockEntityRenderer<T extends net.minecraft.world.level.block.entity.BlockEntity>
        extends com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer<T> {
    public SimSafeBlockEntityRenderer() {}
    public SimSafeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}
    private static final class State<E extends net.minecraft.world.level.block.entity.BlockEntity> extends BlockEntityRenderState {
        E entity; float partial;
    }
    @Override public BlockEntityRenderState createRenderState() { return new State<T>(); }
    @Override @SuppressWarnings("unchecked")
    public void extractRenderState(T entity, BlockEntityRenderState state, float partial, Vec3 camera,
                                  ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderState.extractBase(entity, state, overlay);
        var captured = (State<T>) state; captured.entity = entity; captured.partial = partial;
    }
    @Override @SuppressWarnings("unchecked")
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector output, CameraRenderState camera) {
        var captured = (State<T>) state;
        if (captured.entity == null || isInvalid(captured.entity)) return;
        var buffers = new CapturedRenderBuffers();
        renderSafe(captured.entity, captured.partial, pose, (MultiBufferSource) buffers,
                   state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffers.submit(output);
    }
    @Override protected final void renderSafe(T entity, float partial, PoseStack pose,
            net.createmod.catnip.impl.client.render.MultiBufferSource buffers, int light, int overlay) {
        renderSafe(entity, partial, pose, (MultiBufferSource) buffers::getBuffer, light, overlay);
    }
    protected abstract void renderSafe(T entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay);
}
