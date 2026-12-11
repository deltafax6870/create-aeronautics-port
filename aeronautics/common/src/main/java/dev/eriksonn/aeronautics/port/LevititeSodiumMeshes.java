package dev.eriksonn.aeronautics.port;

import com.mojang.blaze3d.vertex.*;
import dev.eriksonn.aeronautics.index.client.AeroRenderTypes;
import foundry.veil.api.client.render.vertex.VertexArray;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4fc;
import java.util.*;

/** Worker-owned custom section geometry transfers only with an accepted Sodium build result. */
public final class LevititeSodiumMeshes {
    private static final ThreadLocal<Build> BUILD = new ThreadLocal<>();
    private static final Map<RenderSection, Mesh> SECTIONS = new IdentityHashMap<>();
    private static final class Stats {
        final java.util.concurrent.atomic.LongAdder builds=new java.util.concurrent.atomic.LongAdder();
        final java.util.concurrent.atomic.LongAdder quads=new java.util.concurrent.atomic.LongAdder();
        final java.util.concurrent.atomic.LongAdder finished=new java.util.concurrent.atomic.LongAdder();
        final java.util.concurrent.atomic.LongAdder accepted=new java.util.concurrent.atomic.LongAdder();
        final java.util.concurrent.atomic.LongAdder clears=new java.util.concurrent.atomic.LongAdder();
    }
    private static final Stats STATS=Boolean.getBoolean("simulated.port.structureCheck")?new Stats():null;
    public static String diagnostics() { return STATS==null?"disabled":"builds="+STATS.builds.sum()+", customQuads="+STATS.quads.sum()+", finished="+STATS.finished.sum()+", accepted="+STATS.accepted.sum()+", clears="+STATS.clears.sum(); }
    private LevititeSodiumMeshes() {}
    public interface Result { Mesh aeronautics$takeMesh(); void aeronautics$setMesh(Mesh mesh); }
    public static Build begin() {
        if (BUILD.get() != null) throw new IllegalStateException("Nested Sodium section compilation");
        if(STATS!=null)STATS.builds.increment();
        var build = new Build(); BUILD.set(build); return build;
    }
    public static boolean capture(MutableQuadViewImpl quad, float[] brightness, BlockPos pos) {
        var type = quad.itemRenderType();
        if (type != AeroRenderTypes.levitite() && type != AeroRenderTypes.levititeGhosts()) return false;
        if(STATS!=null)STATS.quads.increment();
        var build = BUILD.get();
        if (build == null) throw new IllegalStateException("Levitite quad outside a Sodium section build");
        if (type == AeroRenderTypes.levitite()) build.quad(quad, brightness, pos);
        return true;
    }
    public static void accept(RenderSection section, Result result) {
        var old = SECTIONS.remove(section); if (old != null) old.close();
        var mesh = result.aeronautics$takeMesh(); if (mesh != null) { SECTIONS.put(section, mesh);if(STATS!=null)STATS.accepted.increment(); }
    }
    public static void remove(RenderSection section) { var old = SECTIONS.remove(section); if (old != null) old.close(); }
    public static int meshCount() { return SECTIONS.size(); }
    public static void clear() { if(STATS!=null)STATS.clears.increment();SECTIONS.values().forEach(Mesh::close); SECTIONS.clear(); }
    public static void draw(Matrix4fc view, Matrix4fc projection, double x, double y, double z) {
        var renderer = net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer.instanceNullable();
        if (renderer == null || SECTIONS.isEmpty()) return;
        var selected = new ArrayList<>(SECTIONS.entrySet());
        selected.removeIf(entry -> {
            var section = entry.getKey();
            return section.isDisposed() || !renderer.isBoxVisible(section.getOriginX(),section.getOriginY(),section.getOriginZ(),
                    section.getOriginX()+16,section.getOriginY()+16,section.getOriginZ()+16);
        });
        selected.sort(Comparator.comparingDouble((Map.Entry<RenderSection,Mesh> e) -> e.getKey().getSquaredDistance((float)x,(float)y,(float)z)).reversed());
        int vao = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL30C.GL_VERTEX_ARRAY_BINDING);
        int buffer = org.lwjgl.opengl.GL11C.glGetInteger(org.lwjgl.opengl.GL15C.GL_ARRAY_BUFFER_BINDING);
        var matrices = com.mojang.blaze3d.systems.RenderSystem.getModelViewStack(); matrices.pushMatrix();
        try (var projected = foundry.veil.port.NativeProjectionScope.open(projection, com.mojang.blaze3d.ProjectionType.PERSPECTIVE)) {
            for (var entry : selected) {
                var section = entry.getKey();
                matrices.set(view).translate((float)(section.getOriginX()-x),(float)(section.getOriginY()-y),(float)(section.getOriginZ()-z));
                entry.getValue().draw();
            }
        } finally {
            matrices.popMatrix(); org.lwjgl.opengl.GL30C.glBindVertexArray(vao);
            org.lwjgl.opengl.GL15C.glBindBuffer(org.lwjgl.opengl.GL15C.GL_ARRAY_BUFFER,buffer);
        }
    }
    public static final class Build implements AutoCloseable {
        private ByteBufferBuilder memory;
        private BufferBuilder builder;
        private boolean transferred;
        private void quad(MutableQuadViewImpl quad,float[] brightness,BlockPos pos) {
            if (builder == null) { memory = new ByteBufferBuilder(4096); builder = new BufferBuilder(memory,VertexFormat.Mode.QUADS,AeroRenderTypes.LEVITITE_FORMAT); }
            var faceNormal = quad.faceNormal();
            for (int v=0;v<4;v++) {
                int color = quad.baseColor(v); float shade = brightness[v];
                int r = Math.clamp(Math.round(((color>>>16)&255)*shade),0,255);
                int g = Math.clamp(Math.round(((color>>>8)&255)*shade),0,255);
                int b = Math.clamp(Math.round((color&255)*shade),0,255);
                builder.addVertex((pos.getX()&15)+quad.getX(v),(pos.getY()&15)+quad.getY(v),(pos.getZ()&15)+quad.getZ(v))
                        .setColor(r,g,b,color>>>24).setUv(quad.getTexU(v),quad.getTexV(v)).setLight(quad.getLight(v))
                        .setNormal(quad.hasNormal(v)?quad.normalX(v):faceNormal.x(),
                                quad.hasNormal(v)?quad.normalY(v):faceNormal.y(),
                                quad.hasNormal(v)?quad.normalZ(v):faceNormal.z());
            }
        }
        public Mesh finish() {
            if (builder == null) return null;
            var data = builder.build(); if (data == null) return null;
            transferred = true;if(STATS!=null)STATS.finished.increment();return new Mesh(data,memory);
        }
        @Override public void close() { BUILD.remove(); if (!transferred && memory != null) memory.close(); }
    }
    public static final class Mesh implements AutoCloseable {
        private MeshData pending; private ByteBufferBuilder memory; private VertexArray uploaded;
        private boolean closed;
        private Mesh(MeshData data,ByteBufferBuilder memory) { pending=data;this.memory=memory; }
        public synchronized void draw() {
            if (closed) return;
            if (uploaded == null) {
                var candidate = VertexArray.create();
                try { candidate.upload(pending,VertexArray.DrawUsage.STATIC); uploaded=candidate; }
                catch (Throwable failure) { candidate.free(); throw failure; }
                finally { pending=null; memory.close(); memory=null; }
            }
            uploaded.bind(); uploaded.drawWithRenderType(AeroRenderTypes.levitite());
        }
        @Override public synchronized void close() {
            if (closed) return; closed=true;
            if (pending != null) { pending.close();pending=null; }
            if (memory != null) { memory.close();memory=null; }
            if (uploaded != null) { var old=uploaded;uploaded=null;Minecraft.getInstance().execute(old::free); }
        }
    }
}
