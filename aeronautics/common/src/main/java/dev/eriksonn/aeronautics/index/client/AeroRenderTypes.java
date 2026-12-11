package dev.eriksonn.aeronautics.index.client;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager;
import foundry.veil.api.client.render.VeilRenderBridge;
import foundry.veil.api.client.render.rendertype.VeilRenderState;
import foundry.veil.api.client.render.rendertype.VeilCompositeState;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import static foundry.veil.api.client.render.rendertype.VeilRenderState.*;
import static net.minecraft.client.renderer.rendertype.RenderType.TRANSIENT_BUFFER_SIZE;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import static org.lwjgl.opengl.GL11C.glDisable;
import static org.lwjgl.opengl.GL11C.glEnable;
import static org.lwjgl.opengl.GL30C.GL_RASTERIZER_DISCARD;

public final class AeroRenderTypes {
    // Native BLOCK omits normals; the material's vertex shader still needs face normals for moving lighting.
    public static final VertexFormat LEVITITE_FORMAT = VertexFormat.builder()
            .add("Position", com.mojang.blaze3d.vertex.VertexFormatElement.POSITION)
            .add("Color", com.mojang.blaze3d.vertex.VertexFormatElement.COLOR)
            .add("UV0", com.mojang.blaze3d.vertex.VertexFormatElement.UV0)
            .add("UV2", com.mojang.blaze3d.vertex.VertexFormatElement.UV2)
            .add("Normal", com.mojang.blaze3d.vertex.VertexFormatElement.NORMAL).padding(1).build();
    private static final VeilRenderState.EmptyTextureStateShard BLOCK_SHEET = new VeilRenderState.TextureStateShard(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS, false, true);

    public static final Identifier LEVITITE_SHADER = Aeronautics.path("levitite/levitite");
    private static final ShaderStateShard LEVITITE_SHADER_SHARD = VeilRenderBridge.shaderState(LEVITITE_SHADER);
    private static final VeilRenderState LEVITITE_VISIBILITY = new VeilRenderState("levitite_visibility", () -> {
        if (!dev.eriksonn.aeronautics.port.LevititeDrawContext.prepare(false)) {
            GlStateManager._colorMask(0);
            GlStateManager._depthMask(false);
        }
    }, () -> {
        GlStateManager._colorMask(15);
        GlStateManager._depthMask(true);
    }) { @Override public boolean immediate() { return true; } };

    private static final VeilRenderState GHOST_VISIBILITY = new VeilRenderState("levitite_ghost_visibility", () -> {
        if (!dev.eriksonn.aeronautics.port.LevititeDrawContext.prepare(true)) {
            GlStateManager._colorMask(0); GlStateManager._depthMask(false);
        }
    }, () -> { GlStateManager._colorMask(15); GlStateManager._depthMask(true); }) {
        @Override public boolean immediate() { return true; }
    };

    private static final RenderType LEVITITE = VeilRenderType.create(
            Aeronautics.MOD_ID + ":levitite",
            LEVITITE_FORMAT,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            false,
            true,
            VeilRenderBridge.create(
                            VeilCompositeState.builder()
                                    .setShaderState(LEVITITE_SHADER_SHARD)
                                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                                    .setCullState(CULL)
                                    .setTextureState(BLOCK_SHEET)
                                    .setLightmapState(LIGHTMAP)
                    )
                    .addLayer(LEVITITE_VISIBILITY)
                    .addLayer(VeilRenderBridge.patchState(4))
                    .create(false)
    );

    private static final RenderType LEVITITE_GHOSTS = VeilRenderType.create(
            Aeronautics.MOD_ID + ":levitite_ghosts",
            LEVITITE_FORMAT,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            false,
            true,
            VeilRenderBridge.create(
                            VeilCompositeState.builder()
                                    .setShaderState(LEVITITE_SHADER_SHARD)
                                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                                    .setCullState(NO_CULL)
                                    .setDepthTestState(NO_DEPTH_TEST)
                                    .setWriteMaskState(COLOR_WRITE)
                                    .setTextureState(BLOCK_SHEET)
                                    .setLightmapState(LIGHTMAP)
                    )
                    .addLayer(GHOST_VISIBILITY)
                    .addLayer(VeilRenderBridge.patchState(4))
                    .create(false)
    );

    private AeroRenderTypes() {}

    public static RenderType levitite() {
        return LEVITITE;
    }

    public static RenderType levititeGhosts() {
        return LEVITITE_GHOSTS;
    }

}
