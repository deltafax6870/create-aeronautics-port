package dev.eriksonn.aeronautics.port;

import dev.eriksonn.aeronautics.content.blocks.levitite.LevititeShaderManager;
import dev.eriksonn.aeronautics.index.client.AeroRenderTypes;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.client.Minecraft;

/** Draw-local sublevel effects, applied to the actual Veil program after native pipeline binding. */
public final class LevititeDrawContext {
    private record State(ClientSubLevel sublevel, int layer, foundry.veil.api.client.render.shader.program.ShaderProgram program) {}
    private static final ThreadLocal<Boolean> SUPPRESSED = new ThreadLocal<>();
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();
    private LevititeDrawContext() {}
    public static AutoCloseable enter(ClientSubLevel sublevel, int layer) {
        var before = CURRENT.get(); CURRENT.set(new State(sublevel, layer, null));
        return () -> { if (before == null) CURRENT.remove(); else CURRENT.set(before); };
    }
    public static void useProgram(foundry.veil.api.client.render.shader.program.ShaderProgram program) {
        var state = CURRENT.get();
        if (state != null) CURRENT.set(new State(state.sublevel(), state.layer(), program));
    }
    public static AutoCloseable suppress() {
        var previous = SUPPRESSED.get(); SUPPRESSED.set(true);
        return () -> { if (previous == null) SUPPRESSED.remove(); else SUPPRESSED.set(previous); };
    }
    public static boolean prepare(boolean ghosts) {
        if (Boolean.TRUE.equals(SUPPRESSED.get())) return false;
        var client = Minecraft.getInstance();
        var state = CURRENT.get();
        var shader = state != null && state.program() != null ? state.program() : VeilRenderSystem.renderer().getShaderManager().getShader(AeroRenderTypes.LEVITITE_SHADER);
        if (shader == null || !shader.isValid() || client.level == null) return false;
        var camera = client.gameRenderer.getMainCamera().position();
        var time = shader.getUniform("time");
        if (time != null) time.setFloat(client.level.getGameTime() % 100000 + client.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        if (state == null) {
            if (ghosts) return false;
            LevititeShaderManager.prepareShaderForWorld(foundry.veil.api.client.render.VeilRenderBridge.toShaderInstance(shader)::getUniform, camera.x, camera.y, camera.z);
        } else {
            var manager = LevititeShaderManager.getInstance(state.sublevel());
            if (ghosts && !manager.needsLayers()) return false;
            manager.prepareShaderForSublevel(state.sublevel(), foundry.veil.api.client.render.VeilRenderBridge.toShaderInstance(shader)::getUniform, camera.x, camera.y, camera.z);
        }
        var light = shader.getUniform("SableSkyLightScale");
        if (light != null) light.setFloat(state == null ? 1.0f : state.sublevel().getLatestSkyLightScale() / 15.0f);
        var normalLighting = shader.getUniform("SableEnableNormalLighting");
        if (normalLighting != null) normalLighting.setFloat(state == null ? 0.0f : 1.0f);
        var index = shader.getUniform("layerIndex");
        if (index != null) index.setInt(state == null ? 0 : state.layer());
        return VeilRenderSystem.tessellationSupported();
    }
}
