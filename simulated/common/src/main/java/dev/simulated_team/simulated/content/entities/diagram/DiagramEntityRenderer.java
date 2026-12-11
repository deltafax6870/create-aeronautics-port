package dev.simulated_team.simulated.content.entities.diagram;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.port.CapturedRenderBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import dev.simulated_team.simulated.port.SimPartials;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;

public class DiagramEntityRenderer extends EntityRenderer<DiagramEntity, DiagramEntityRenderer.State> {
    public static final class State extends EntityRenderState {
        int size;
        float yaw;
        float pitch;
    }

    public DiagramEntityRenderer(final EntityRendererProvider.Context context) { super(context); }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(final DiagramEntity entity, final State state, final float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.size;
        state.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.pitch = entity.getXRot();
    }

    @Override public void submit(final State state, final PoseStack pose, final SubmitNodeCollector output,
                                 final CameraRenderState camera) {
        final PartialModel model = state.size == 3 ? SimPartialModels.CONTRAPTION_DIAGRAM_3x3
                : state.size == 2 ? SimPartialModels.CONTRAPTION_DIAGRAM_2x2 : SimPartialModels.CONTRAPTION_DIAGRAM_1x1;
        final SimBuffer buffer = SimPartials.partial(model, Blocks.AIR.defaultBlockState());
        buffer.rotateYDegrees(-state.yaw).rotateXDegrees(90F + state.pitch).translate(-.5, -1 / 32F, -.5);
        if (state.size == 2) buffer.translate(.5, 0, -.5);
        final CapturedRenderBuffers captured = new CapturedRenderBuffers();
        buffer.disableDiffuse().light(state.lightCoords).renderInto(pose, captured.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock()));
        captured.submit(output);
        super.submit(state, pose, output, camera);
    }
}
