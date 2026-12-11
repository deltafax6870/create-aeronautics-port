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
    private static final VeilRenderState.EmptyTextureStateShard BLOCK_SHEET = new VeilRenderState.TextureStateShard(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS, false, true);

    public static final Identifier LEVITITE_SHADER = Aeronautics.path("levitite/levitite");
    private static final ShaderStateShard LEVITITE_SHADER_SHARD = VeilRenderBridge.shaderState(LEVITITE_SHADER);
    private static final VeilRenderState LEVITITE_VISIBILITY = new VeilRenderState("levitite_visibility", () -> {
        if (!LevititeShaderManager.isEnabled()) {
            GlStateManager._colorMask(0);
            GlStateManager._depthMask(false);
        }
    }, () -> {
        GlStateManager._colorMask(15);
        GlStateManager._depthMask(true);
    }) { @Override public boolean immediate() { return true; } };

    private static final RenderType LEVITITE = VeilRenderType.create(
            Aeronautics.MOD_ID + ":levitite",
            DefaultVertexFormat.BLOCK,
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
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            TRANSIENT_BUFFER_SIZE,
            false,
            true,
            VeilRenderBridge.create(
                            VeilCompositeState.builder()
                                    .setShaderState(LEVITITE_SHADER_SHARD)
                                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                                    .setCullState(NO_CULL)
                                    .setTextureState(BLOCK_SHEET)
                                    .setLightmapState(LIGHTMAP)
                    )
                    .addLayer(LEVITITE_VISIBILITY)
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
