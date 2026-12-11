package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Keep existing renderer geometry while submitting through the native renderer. */
public class SimSmartBlockEntityRenderer<T extends SmartBlockEntity> extends SmartBlockEntityRenderer<T> {
    public SimSmartBlockEntityRenderer(BlockEntityRendererProvider.Context context) { super(context); }
    private static final class State<E extends SmartBlockEntity> extends SmartRenderState {
        @SuppressWarnings("unchecked") E entity() { return (E) blockEntity; }
        float partialTick() { return partialTicks; }
    }
    @Override public BlockEntityRenderState createRenderState() { return new State<T>(); }
    @Override @SuppressWarnings("unchecked")
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector output, CameraRenderState camera) {
        super.submit(state, pose, output, camera);
        if (!(state instanceof State<?> captured)) return;
        T blockEntity = (T) captured.entity();
        if (blockEntity == null || isInvalid(blockEntity)) return;
        var buffers = new CapturedRenderBuffers();
        renderSafe(blockEntity, captured.partialTick(), pose, (MultiBufferSource) buffers, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffers.submit(output);
    }
    @Override
    protected final void renderSafe(T blockEntity, float partialTick, PoseStack pose,
            net.createmod.catnip.impl.client.render.MultiBufferSource buffers, int light, int overlay) {
        super.renderSafe(blockEntity, partialTick, pose, buffers, light, overlay);
        renderSafe(blockEntity, partialTick, pose, (MultiBufferSource) buffers::getBuffer, light, overlay);
    }
    // Filtering, names and other inherited behaviors are submitted by super.submit.
    // Subclasses keep their geometry in this hook; legacy super calls do not duplicate behaviors.
    protected void renderSafe(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {}
}
