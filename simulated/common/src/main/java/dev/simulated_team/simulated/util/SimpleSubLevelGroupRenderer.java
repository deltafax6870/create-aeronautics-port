package dev.simulated_team.simulated.util;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.mixinhelpers.sublevel_render.vanilla.VanillaSubLevelBlockEntityRenderer;
import dev.ryanhcode.sable.mixinterface.BlockEntityRenderDispatcherExtension;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.flywheel.SubLevelEmbedding;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderData;
import dev.ryanhcode.sable.sublevel.render.dispatcher.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.dispatcher.VanillaSubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.vanilla.VanillaSingleSubLevelRenderData;
import dev.simulated_team.simulated.mixin_interface.diagram.LightTextureExtension;
import dev.simulated_team.simulated.mixin_interface.diagram.VisualManagerExtension;
import dev.simulated_team.simulated.mixin_interface.diagram.VisualizationManagerExtension;
import foundry.veil.api.client.render.CameraMatrices;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.framebuffer.AdvancedFbo;
import foundry.veil.impl.client.render.perspective.LevelPerspectiveCamera;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

import java.util.Collection;
import java.util.List;

public class SimpleSubLevelGroupRenderer {
    private static final LevelPerspectiveCamera CAMERA = new LevelPerspectiveCamera();
    private static final Matrix4f TRANSFORM = new Matrix4f();
    private static final Matrix4f BACKUP_PROJECTION = new Matrix4f();
    private static final CameraMatrices BACKUP_CAMERA_MATRICES = new CameraMatrices();
    public static boolean RENDERING_SIMPLE = false;

    /**
     * @return the chain of sub-levels that should render with a given sub-level into a diagram
     */
    public static Collection<ClientSubLevel> getRenderedChain(final ClientSubLevel subLevel) {
        final ObjectOpenHashSet<ClientSubLevel> visited = new ObjectOpenHashSet<>();
        final ObjectOpenHashSet<ClientSubLevel> frontier = new ObjectOpenHashSet<>();

        frontier.add(subLevel);

        while (!frontier.isEmpty()) {
            final ClientSubLevel current = frontier.iterator().next();

            frontier.remove(current);
            visited.add(current);

            final Iterable<SubLevel> intersecting = Sable.HELPER.getAllIntersecting(current.getLevel(), new BoundingBox3d(current.boundingBox()));

            // Intersecting dependencies
            for (final SubLevel neighbor : intersecting) {
                final ClientSubLevel serverNeighbor = (ClientSubLevel) neighbor;

                if (!visited.contains(serverNeighbor)) {
                    frontier.add(serverNeighbor);
                }
            }
        }

        return visited;
    }

    public static void renderChain(final SubLevel subLevel, final AdvancedFbo fbo, final Matrix4f modelView, final Matrix4f projectionMat, final Vector3d cameraPosition, final Quaternionf orientation, final float partialTicks) {
        final ClientSubLevel clientSubLevel = (ClientSubLevel) subLevel;
        final ClientLevel level = clientSubLevel.getLevel();
        final Collection<ClientSubLevel> subLevels = SimpleSubLevelGroupRenderer.getRenderedChain(clientSubLevel);

        renderGroup(level, subLevels, fbo, modelView, projectionMat, cameraPosition, orientation, partialTicks, true);
    }

    public static void renderGroup(final ClientLevel level, final Collection<ClientSubLevel> subLevels,
            final AdvancedFbo fbo, final Matrix4f modelView, final Matrix4f projectionMat,
            final Vector3d cameraPosition, final Quaternionf orientation, final float partialTicks, final boolean renderPlayers) {
        final Minecraft minecraft = Minecraft.getInstance();
        final GameRenderer game = minecraft.gameRenderer;
        final var buffers = minecraft.renderBuffers();
        final var buffer = buffers.bufferSource();
        buffer.endBatch();
        if (subLevels.isEmpty()) return;

        final var camera = new LevelPerspectiveCamera();
        camera.setup(cameraPosition, null, level, orientation, 0);
        final Matrix4f view = new Matrix4f(modelView).rotate(camera.rotation());
        camera.setProjection(projectionMat, view);
        final var state = new net.minecraft.client.renderer.state.level.LevelRenderState();
        camera.extractRenderState(state.cameraRenderState, partialTicks);
        final var nodes = new net.minecraft.client.renderer.SubmitNodeStorage();
        final var entityDispatcher = minecraft.getEntityRenderDispatcher();
        final var oldCamera = entityDispatcher.camera;
        final var oldCrosshair = entityDispatcher.crosshairPickEntity;
        final var blockDispatcher = minecraft.getBlockEntityRenderDispatcher();
        final var oldBlockCamera = ((dev.simulated_team.simulated.mixin.diagram.BlockEntityDispatcherAccessor)blockDispatcher).simulated$cameraPosition();
        final var beRenderer = new VanillaSubLevelBlockEntityRenderer(blockDispatcher, new Long2ObjectOpenHashMap<>());
        final var visualization = VisualizationManager.get(level);
        final var visualState = visualization instanceof VisualizationManagerExtension extension ? extension : null;
        final boolean oldDrawing = visualState != null && visualState.simulated$isDrawingDiagram();
        final boolean oldSimple = RENDERING_SIMPLE;
        final var drawFbo = VeilRenderSystem.renderer().getDynamicBufferManger().getDynamicFbo(fbo);
        final var target = drawFbo.toRenderTarget();
        final var main = minecraft.getMainRenderTarget();
        final var targetAccess = (foundry.veil.port.FramebufferTargetOverride)main;
        final var oldTarget = targetAccess.veil$targetOverride();
        final var oldColor = RenderSystem.outputColorTextureOverride;
        final var oldDepth = RenderSystem.outputDepthTextureOverride;
        final var oldFog = RenderSystem.getShaderFog();
        final var oldLights = RenderSystem.getShaderLights();
        final var oldGlobals = RenderSystem.getGlobalSettingsUniform();
        final var oldTransforms = foundry.veil.port.NativeUniformState.transformBinding();
        final var matrices = VeilRenderSystem.renderer().getCameraMatrices();
        final var savedMatrices = new CameraMatrices(); matrices.backup(savedMatrices);
        final var modelStack = RenderSystem.getModelViewStack();
        final int oldDrawFbo = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL30C.GL_DRAW_FRAMEBUFFER_BINDING);
        final int oldReadFbo = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER_BINDING);
        final int[] viewport = new int[4]; org.lwjgl.opengl.GL11C.glGetIntegerv(org.lwjgl.opengl.GL11C.GL_VIEWPORT, viewport);
        final var type = java.lang.Math.abs(projectionMat.m33()-1) < 1e-6f
                ? com.mojang.blaze3d.ProjectionType.ORTHOGRAPHIC : com.mojang.blaze3d.ProjectionType.PERSPECTIVE;
        modelStack.pushMatrix();
        try (var projection = foundry.veil.port.NativeProjectionScope.open(projectionMat, type);
             var fog = new net.minecraft.client.renderer.fog.FogRenderer();
             var globals = new net.minecraft.client.renderer.GlobalSettingsUniform();
             var features = new net.minecraft.client.renderer.feature.FeatureRenderDispatcher(nodes, minecraft.getModelManager(),
                     buffer, minecraft.getAtlasManager(), buffers.outlineBufferSource(), buffers.crumblingBufferSource(), minecraft.font, game.getGameRenderState())) {
            targetAccess.veil$targetOverride(target);
            RenderSystem.outputColorTextureOverride = target.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = target.getDepthTextureView();
            drawFbo.bind(true);
            modelStack.set(view);
            final var offscreen = new CameraMatrices();
            offscreen.getProjectionMatrix().set(projectionMat);
            projectionMat.invert(offscreen.getInverseProjectionMatrix());
            offscreen.getViewMatrix().set(view); view.invert(offscreen.getInverseViewMatrix());
            offscreen.getInverseViewMatrix().normal(offscreen.getInverseViewRotMatrix());
            offscreen.getCameraPosition().set(cameraPosition); offscreen.getCameraBobOffset().zero();
            if (type == com.mojang.blaze3d.ProjectionType.ORTHOGRAPHIC) {
                offscreen.setNearPlane((projectionMat.m32()+1)/projectionMat.m22());
                offscreen.setFarPlane((projectionMat.m32()-1)/projectionMat.m22());
            } else {
                offscreen.setNearPlane(projectionMat.m32()/(projectionMat.m22()-1));
                offscreen.setFarPlane(projectionMat.m32()/(projectionMat.m22()+1));
            }
            matrices.restore(offscreen);
            final var fogData = state.cameraRenderState.fogData;
            fogData.environmentalStart = fogData.environmentalEnd = fogData.renderDistanceStart = fogData.renderDistanceEnd
                    = fogData.skyEnd = fogData.cloudEnd = Float.MAX_VALUE;
            fog.updateBuffer(fogData); RenderSystem.setShaderFog(fog.getBuffer(net.minecraft.client.renderer.fog.FogRenderer.FogMode.WORLD));
            final var options = game.getGameRenderState().optionsRenderState;
            globals.update(drawFbo.getWidth(), drawFbo.getHeight(), options.glintStrength, level.getGameTime(), minecraft.getDeltaTracker(),
                    options.menuBackgroundBlurriness, state.cameraRenderState.pos, options.textureFiltering == net.minecraft.client.TextureFilteringMethod.RGSS);
            game.getLighting().setupFor(Lighting.Entry.LEVEL);
            entityDispatcher.prepare(camera, null); blockDispatcher.prepare(camera.position());
            if (visualState != null) visualState.sable$setDrawingDiagram(true);

            final var dispatcher = SubLevelRenderDispatcher.get();
            try (var light = dev.simulated_team.simulated.port.DiagramLightmap.open(true)) {
                RENDERING_SIMPLE = true;
                for (var layer : net.minecraft.client.renderer.chunk.ChunkSectionLayer.values()) {
                    var renderType = dev.ryanhcode.sable.port.SableBlockModels.renderType(layer);
                    try (var shader = dev.ryanhcode.sable.port.SableNativeProgram.of(renderType)) {
                        dispatcher.renderSectionLayer(subLevels, renderType, shader, cameraPosition.x, cameraPosition.y, cameraPosition.z, view, projectionMat, partialTicks);
                    }
                }
                dispatcher.renderAfterSections(subLevels, cameraPosition.x, cameraPosition.y, cameraPosition.z, view, projectionMat, partialTicks);
            } finally { RENDERING_SIMPLE = oldSimple; }

            try (var light = dev.simulated_team.simulated.port.DiagramLightmap.open(false)) {
                beRenderer.beginFrame(state, false);
                try {
                    // Instanced block entities also have real native renderers; extract them in diagram mode.
                    if (visualization != null && visualization.blockEntities() instanceof VisualManagerExtension embeddingSource) {
                        var extension = (BlockEntityRenderDispatcherExtension)blockDispatcher;
                        for (var sublevel : subLevels) {
                            var embedding = embeddingSource.sable$getBEEmbeddingInfo(sublevel);
                            if (embedding == null) continue;
                            var center = sublevel.renderPose().rotationPoint();
                            var transform = sublevel.getRenderData().getTransformation(cameraPosition.x, cameraPosition.y, cameraPosition.z);
                            var local = transform.invert(new Matrix4f()).transformPosition(new Vector3f());
                            extension.sable$setCameraPosition(new Vec3(local.x+center.x(),local.y+center.y(),local.z+center.z()));
                            var pose = new PoseStack(); pose.mulPose(transform);
                            beRenderer.renderBlockEntities(embedding.blockEntities(), pose, partialTicks, center.x(), center.y(), center.z());
                        }
                    }
                    dispatcher.renderBlockEntities(subLevels, beRenderer, cameraPosition.x, cameraPosition.y, cameraPosition.z, partialTicks);
                    // Include global renderers omitted from section meshes, with deduplication in the extractor.
                    for (var entity : level.getGloballyRenderedBlockEntities()) {
                        var owner = Sable.HELPER.getContainingClient(entity);
                        if (!(owner instanceof ClientSubLevel sublevel) || !subLevels.contains(sublevel)) continue;
                        var center = sublevel.renderPose().rotationPoint();
                        var transform = sublevel.getRenderData().getTransformation(cameraPosition.x,cameraPosition.y,cameraPosition.z);
                        var local = transform.invert(new Matrix4f()).transformPosition(new Vector3f());
                        ((BlockEntityRenderDispatcherExtension)blockDispatcher).sable$setCameraPosition(new Vec3(local.x+center.x(),local.y+center.y(),local.z+center.z()));
                        var pose = new PoseStack(); pose.mulPose(transform);
                        beRenderer.renderSingleBE(entity, pose, partialTicks, center.x(), center.y(), center.z());
                    }
                    final var pose = new PoseStack();
                    for (var entityState : state.blockEntityRenderStates)
                        beRenderer.submit(entityState, pose, () -> blockDispatcher.submit(entityState, pose, nodes, state.cameraRenderState));
                } finally {
                    ((BlockEntityRenderDispatcherExtension)blockDispatcher).sable$setCameraPosition(null);
                    beRenderer.endFrame();
                }
                final var seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Entity, Boolean>());
                for (var sublevel : subLevels) {
                    for (var entity : level.getEntitiesOfClass(Entity.class, sublevel.getPlot().getBoundingBox().toAABB().inflate(16))) {
                        if (!renderPlayers && entity instanceof Player) continue;
                        if (Sable.HELPER.getContaining(entity) != sublevel && Sable.HELPER.getTrackingOrVehicleSubLevel(entity) != sublevel) continue;
                        if (!seen.add(entity)) continue;
                        float tick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(entity));
                        var snapshot = entityDispatcher.extractEntity(entity, tick);
                        entityDispatcher.submit(snapshot, state.cameraRenderState, snapshot.x-cameraPosition.x, snapshot.y-cameraPosition.y,
                                snapshot.z-cameraPosition.z, new PoseStack(), nodes);
                    }
                }
                features.renderAllFeatures(); buffer.endBatch(); features.endFrame(); nodes.endFrame();
            }
        } finally {
            try { buffer.endBatch(); } finally {
            nodes.clear(); RENDERING_SIMPLE = oldSimple;
            if (visualState != null) visualState.sable$setDrawingDiagram(oldDrawing);
            entityDispatcher.prepare(oldCamera, oldCrosshair); blockDispatcher.prepare(oldBlockCamera);
            RenderSystem.setShaderFog(oldFog); RenderSystem.setShaderLights(oldLights); RenderSystem.setGlobalSettingsUniform(oldGlobals);
            foundry.veil.port.NativeUniformState.restoreTransform(oldTransforms);
            RenderSystem.outputColorTextureOverride = oldColor; RenderSystem.outputDepthTextureOverride = oldDepth;
            targetAccess.veil$targetOverride(oldTarget); matrices.restore(savedMatrices); modelStack.popMatrix();
            com.mojang.blaze3d.opengl.GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30C.GL_DRAW_FRAMEBUFFER, oldDrawFbo);
            com.mojang.blaze3d.opengl.GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER, oldReadFbo);
            com.mojang.blaze3d.opengl.GlStateManager._viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            }
        }
    }
}
