package dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.simulated_team.simulated.port.SimSmartBlockEntityRenderer;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroPartialModels;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.util.SimColors;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import net.createmod.catnip.api.client.render.CachedBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import net.createmod.ponder.api.client.level.PonderLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class HotAirBurnerRenderer extends SimSmartBlockEntityRenderer<HotAirBurnerBlockEntity> {
    private static final Identifier BURNER_FLAME_SHADER = Aeronautics.path("burner_flame");

    private static final RenderType FLAME_TYPE = foundry.veil.api.client.render.rendertype.VeilRenderType.create(
            "aeronautics:burner_flame", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS,
            RenderType.TRANSIENT_BUFFER_SIZE, false, true,
            foundry.veil.api.client.render.rendertype.VeilCompositeState.builder()
                    .setShaderState(foundry.veil.api.client.render.VeilRenderBridge.shaderState(BURNER_FLAME_SHADER))
                    .setTransparencyState(foundry.veil.api.client.render.rendertype.VeilRenderState.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(foundry.veil.api.client.render.rendertype.VeilRenderState.NO_CULL)
                    .createCompositeState(false));

    public HotAirBurnerRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final HotAirBurnerBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        final float signalStrength = Math.max(0, be.getSignalStrength() / 15F);
        final SimBuffer indicator = dev.simulated_team.simulated.port.SimPartials.partial(AeroPartialModels.HOT_AIR_BURNER_INDICATOR, be.getBlockState());
        final VertexConsumer vb = buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.cutoutMovingBlock());
        indicator.light(light)
                .color(SimColors.redstone(signalStrength))
                .renderInto(ms, vb);

        if (signalStrength <= 0.0) {
            return;
        }

        ms.pushPose();
        ms.translate(-0.5, 0.35, 0.5);

        final BlockPos pos = be.getBlockPos();
        final Vec3 center = pos.getCenter();

        final Minecraft minecraft = Minecraft.getInstance();
        Vec3 camera = minecraft.gameRenderer.getMainCamera().position();

        if (be.getLevel() instanceof PonderLevel) {
            camera = minecraft.getCameraEntity().getPosition(partialTicks);
        }

        final SubLevel sublevel = Sable.HELPER.getContaining(be);
        if (sublevel != null) {
            camera = sublevel.logicalPose().transformPositionInverse(camera);
        }

        final float angle = (float) Math.atan2(camera.z() - center.z(), camera.x() - center.x());

        final HotAirBurnerBlock.Variant variant = be.getBlockState().getValue(HotAirBurnerBlock.VARIANT);
        final float palette = variant == HotAirBurnerBlock.Variant.FIRE ? 0.25f : 0.75f;

        final float flameRenderTime = (float) Mth.lerp(partialTicks, be.lastRenderTime, be.renderTime) + be.getTimeOffset();
        final float intensity = be.getFlameIntensity(partialTicks);
        ms.rotateAround(Axis.YP.rotation((float) (-angle + Math.PI * 0.5f)), 1.0f, 0.0f, 0.0f);
        if (!(buffer instanceof dev.simulated_team.simulated.port.CapturedRenderBuffers captured))
            throw new IllegalStateException("Burner flame requires native captured render submission");
        captured.enqueue(ms, (frozen, collector) -> collector.submitCustomGeometry(frozen, FLAME_TYPE,
                (pose, unused) -> renderFlame(pose, flameRenderTime, intensity, palette)));
        ms.popPose();

        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
    }

    private static void renderFlame(final PoseStack.Pose poseState, float time, float intensity, float palette) {
        final float size = 2.0f;

        final BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        final ShaderProgram shader = VeilRenderSystem.renderer().getShaderManager().getShader(BURNER_FLAME_SHADER);
        if (shader == null || !shader.isValid()) return;
        shader.getUniformSafe("FlameRenderTime").setFloat(time);
        shader.getUniformSafe("Intensity").setFloat(intensity);
        shader.getUniformSafe("Palette").setFloat(palette);

        final Matrix4f pose = poseState.pose();
        builder.addVertex(pose, 0.0f, 0.0f, 0.0f).setUv(0.0f, 1.0f);
        builder.addVertex(pose, size, 0.0f, 0.0f).setUv(1.0f, 1.0f);
        builder.addVertex(pose, size, size, 0.0f).setUv(1.0f, 0.0f);
        builder.addVertex(pose, 0.0f, size, 0.0f).setUv(0.0f, 0.0f);

        int vao = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL30C.GL_VERTEX_ARRAY_BINDING);
        int vertexBuffer = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL15C.GL_ARRAY_BUFFER_BINDING);
        var array = foundry.veil.api.client.render.vertex.VertexArray.create();
        try {
            array.upload(builder.buildOrThrow(), foundry.veil.api.client.render.vertex.VertexArray.DrawUsage.STREAM);
            array.bind(); array.drawWithRenderType(FLAME_TYPE);
        } finally {
            array.free(); org.lwjgl.opengl.GL30C.glBindVertexArray(vao);
            org.lwjgl.opengl.GL15C.glBindBuffer(org.lwjgl.opengl.GL15C.GL_ARRAY_BUFFER, vertexBuffer);
        }

    }
}
