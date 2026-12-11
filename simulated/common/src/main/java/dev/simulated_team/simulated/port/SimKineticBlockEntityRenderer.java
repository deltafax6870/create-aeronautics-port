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
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

/** Submit legacy kinetic geometry through native frozen vertex batches. */
public class SimKineticBlockEntityRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {
    public SimKineticBlockEntityRenderer(BlockEntityRendererProvider.Context context) { super(context); }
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
    protected SimBuffer getRotatedModel(T entity, BlockState state) {
        return SimBuffer.wrap(net.createmod.catnip.api.client.render.CachedBuffers.block(state));
    }
    protected RenderType getRenderType(T entity, BlockState state) {
        return getRotatingRenderType(getRotatingModelParts(entity, state));
    }
    protected void renderSafe(T entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (VisualizationManager.supportsVisualization(entity.getLevel())) return;
        var state = getRenderedBlockState(entity);
        renderRotatingBuffer(entity, getRotatedModel(entity, state), pose, buffers.getBuffer(getRenderType(entity, state)), light);
    }
    public static SimBuffer kineticRotationTransform(SimBuffer buffer, KineticBlockEntity entity,
            Direction.Axis axis, float angle, int light) {
        return SimBuffer.wrap(KineticBlockEntityRenderer.kineticRotationTransform(buffer, entity, axis, angle, light));
    }
    public static SimBuffer standardKineticRotationTransform(SimBuffer buffer, KineticBlockEntity entity, int light) {
        return SimBuffer.wrap(KineticBlockEntityRenderer.standardKineticRotationTransform(buffer, entity, light));
    }
}
