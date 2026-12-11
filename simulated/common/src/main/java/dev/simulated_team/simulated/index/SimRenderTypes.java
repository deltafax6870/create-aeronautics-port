package dev.simulated_team.simulated.index;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.simibubi.create.foundation.render.RenderTypes;
import dev.simulated_team.simulated.Simulated;
import foundry.veil.api.client.render.VeilRenderBridge;
import net.minecraft.util.Util;
import foundry.veil.api.client.render.rendertype.VeilRenderState;
import foundry.veil.api.client.render.rendertype.VeilCompositeState;
import static foundry.veil.api.client.render.rendertype.VeilRenderState.*;
import static foundry.veil.api.client.render.rendertype.VeilRenderType.create;
import static net.minecraft.client.renderer.rendertype.RenderType.TRANSIENT_BUFFER_SIZE;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.Identifier;
import java.util.function.Function;

public final class SimRenderTypes {
    private static final EmptyTextureStateShard BLOCK_SHEET_MIPPED = new VeilRenderState.TextureStateShard(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS, false, true);
    private static final ShaderStateShard POSITION_COLOR_TEX_LIGHTMAP_SHADER = new ShaderStateShard(() -> net.minecraft.client.renderer.RenderPipelines.TEXT);

    private static final RenderType STAFF_OVERLAY = create(
            Simulated.MOD_ID + ":staff_overlay/staff_overlay",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLE_STRIP,
            TRANSIENT_BUFFER_SIZE,
            false,
            true,
            VeilCompositeState.builder()
                    .setShaderState(VeilRenderBridge.shaderState(Simulated.path("staff_overlay/staff_overlay")))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(VeilRenderState.COLOR_WRITE)
                    .setDepthTestState(VeilRenderState.NO_DEPTH_TEST)
                    .setCullState(CULL)
                    .createCompositeState(false)
    );
    private static final RenderType LASER = create(
            Simulated.MOD_ID + ":laser",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            false,
            true,
            VeilCompositeState.builder()
                    .setShaderState(VeilRenderBridge.shaderState(Simulated.path("laser/laser")))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .createCompositeState(false)
    );
    private static final RenderType LENS = create(
            Simulated.MOD_ID + ":laser_pointer_lens",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            true,
            true,
            VeilCompositeState.builder()
                    .setLightmapState(LIGHTMAP)
                    .setTextureState(BLOCK_SHEET_MIPPED)
                    .setShaderState(VeilRenderBridge.shaderState(Simulated.path("laser_pointer/lens")))
                    .createCompositeState(true));

    private static final VertexFormat SPRING_FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Stress", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("UV2", VertexFormatElement.UV2)
            .add("Normal", VertexFormatElement.NORMAL)
            .padding(1)
            .build();

    private static final RenderType LOCK = create(
            Simulated.MOD_ID + ":lock",
            DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            true,
            false,
            VeilCompositeState.builder()
                    .setShaderState(POSITION_COLOR_TEX_LIGHTMAP_SHADER)
                    .setLightmapState(LIGHTMAP)
                    .setDepthTestState(VeilRenderState.NO_DEPTH_TEST)
                    .setCullState(VeilRenderState.NO_CULL)
                    .setTextureState(new VeilRenderState.TextureStateShard(Simulated.path("textures/gui/lock.png"), false, false))
                    .createCompositeState(true));

    private static final RenderType ROPE = create(
            Simulated.MOD_ID + ":rope",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            true,
            false,
            VeilCompositeState.builder()
                    .setShaderState(VeilRenderBridge.shaderState(Simulated.path("rope/rope")))
                    .setTextureState(new VeilRenderState.TextureStateShard(Simulated.path("textures/block/rope_particle.png"), false, false))
                    .setLightmapState(LIGHTMAP)
                    .setCullState(CULL)
                    .createCompositeState(false));

    private static final Function<Identifier, RenderType> SPRING = Util.memoize((Identifier texture) -> {
        VeilCompositeState state = VeilCompositeState.builder()
                .setShaderState(VeilRenderBridge.shaderState(Simulated.path("spring/spring")))
                .setTextureState(new VeilRenderState.TextureStateShard(texture, false, false))
                .setTransparencyState(NO_TRANSPARENCY)
                .setLightmapState(LIGHTMAP)
                .setOverlayState(OVERLAY)
                .createCompositeState(true);
        return create("spring", SPRING_FORMAT, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, true, false, state);
    });

    private SimRenderTypes() {}

    public static RenderType staffOverlay() {
        return STAFF_OVERLAY;
    }

    public static RenderType laser() {
        return LASER;
    }

    public static RenderType lens() {
        return LENS;
    }

    public static RenderType lock() {
        return LOCK;
    }

    public static RenderType rope() {
        return ROPE;
    }

    public static RenderType itemGlowingSolid(boolean shadersActive) {
        return shadersActive ? Sheets.cutoutBlockItemSheet() : RenderTypes.itemGlowingSolid();
    }

    public static RenderType itemGlowingTranslucent(boolean shadersActive) {
        return shadersActive ? Sheets.translucentBlockItemSheet() : RenderTypes.itemGlowingTranslucent();
    }

    public static RenderType spring(final Identifier texture) {
        return SPRING.apply(texture);
    }
}
