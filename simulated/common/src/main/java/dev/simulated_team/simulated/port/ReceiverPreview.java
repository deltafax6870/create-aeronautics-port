package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.joml.Matrix3x2f;

/** Depth-shared receiver body and animated plates in a native UI render target. */
@EventBusSubscriber(modid = "simulated", value = Dist.CLIENT)
public final class ReceiverPreview {
    private ReceiverPreview() {}
    public record State(BlockState block, PartialModel plate, float min, float max, int x0, int y0, int x1, int y1,
                        Matrix3x2f pose, ScreenRectangle scissorArea) implements PictureInPictureRenderState {
        @Override public float scale() { return 40; }
        @Override public ScreenRectangle bounds() { return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea); }
    }
    public static void submit(GuiGraphicsExtractor graphics, BlockState block, PartialModel plate, float min, float max, int x, int y) {
        graphics.submitPictureInPictureRenderState(new State(block, plate, min, max, x-64, y-64, x+64, y+64,
            new Matrix3x2f(graphics.pose()), graphics.peekScissorStack()));
    }
    @SubscribeEvent public static void register(RegisterPictureInPictureRenderersEvent event) { event.register(State.class, Renderer::new); }
    private static final class Renderer extends PictureInPictureRenderer<State> {
        Renderer(MultiBufferSource.BufferSource buffers) { super(buffers); }
        @Override public Class<State> getRenderStateClass() { return State.class; }
        @Override protected String getTextureLabel() { return "simulated receiver preview"; }
        @Override protected float getTranslateY(int height, int guiScale) { return height/2F; }
        @Override protected void renderToTexture(State state, PoseStack pose) {
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(com.mojang.blaze3d.platform.Lighting.Entry.ENTITY_IN_UI);
            pose.mulPose(Axis.XP.rotationDegrees(-22)); pose.mulPose(Axis.YP.rotationDegrees(63));
            for (boolean bottom : new boolean[]{true,false}) {
                pose.pushPose();
                if (!bottom) pose.translate(0, -0.5/16.0, 0);
                pose.translate(0, -(bottom ? state.min() : state.max())/16.0, 0);
                SimPartials.partial(state.plate(), state.block()).light(15728880)
                    .renderInto(pose, bufferSource.getBuffer(RenderTypes.cutoutMovingBlock()));
                pose.popPose();
            }
            net.createmod.catnip.api.client.render.CachedBuffers.block(state.block()).light(15728880)
                .renderInto(pose, bufferSource.getBuffer(RenderTypes.cutoutMovingBlock()));
        }
    }
}
