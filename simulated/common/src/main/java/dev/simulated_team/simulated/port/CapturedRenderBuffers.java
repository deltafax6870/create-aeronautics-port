package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

/** Capture already-transformed geometry and enqueue it without a second transform. */
public final class CapturedRenderBuffers implements net.minecraft.client.renderer.MultiBufferSource,
        net.createmod.catnip.impl.client.render.MultiBufferSource {
    private final Map<RenderType, VertexRecorder> buffers = new LinkedHashMap<>();
    private boolean submitted;
    private final java.util.List<java.util.function.Consumer<SubmitNodeCollector>> nativeSubmissions = new java.util.ArrayList<>();
    public void enqueue(PoseStack pose, java.util.function.BiConsumer<PoseStack,SubmitNodeCollector> submission) {
        if(submitted)throw new IllegalStateException("Render buffers are already submitted");
        var frozen=pose.last().copy();
        nativeSubmissions.add(output->{var copy=new PoseStack();copy.last().set(frozen);submission.accept(copy,output);});
    }
    @Override public VertexConsumer getBuffer(RenderType type) {
        if (submitted) throw new IllegalStateException("Render buffers are already submitted");
        return buffers.computeIfAbsent(java.util.Objects.requireNonNull(type), ignored -> new VertexRecorder());
    }
    public void submit(SubmitNodeCollector output) {
        if (submitted) throw new IllegalStateException("Render buffers can only be submitted once");
        submitted = true;
        PoseStack identity = new PoseStack();
        buffers.forEach((type, vertices) -> {
            var replay = vertices.freeze();
            if (!vertices.isEmpty()) output.submitCustomGeometry(identity, type, (pose, target) -> replay.accept(target));
        });
        nativeSubmissions.forEach(submission -> submission.accept(output));
    }
}
