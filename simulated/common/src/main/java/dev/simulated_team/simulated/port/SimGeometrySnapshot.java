package dev.simulated_team.simulated.port;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

/** Captures procedural vertices during extraction; native submission retains no entity or world. */
public final class SimGeometrySnapshot implements MultiBufferSource {
    private final Map<RenderType, Builder> builders = new LinkedHashMap<>();
    @Override public VertexConsumer getBuffer(RenderType type) { return builders.computeIfAbsent(type, ignored -> new Builder()); }
    public List<Geometry> freeze() {
        var output = new ArrayList<Geometry>(builders.size());
        builders.forEach((type,builder) -> output.add(new Geometry(type,builder.values.toFloatArray(),builder.attributes.toIntArray())));
        return List.copyOf(output);
    }
    public record Geometry(RenderType type,float[] values,int[] attributes) {
        public void submit(PoseStack pose, SubmitNodeCollector output) {
            output.submitCustomGeometry(pose,type,(transform,vertices) -> {
                for (int vertex=0;vertex<attributes.length/3;vertex++) {
                    int f=vertex*9,i=vertex*3;
                    vertices.addVertex(transform.pose(),values[f],values[f+1],values[f+2]).setColor(attributes[i])
                            .setUv(values[f+3],values[f+4]).setOverlay(attributes[i+1]).setLight(attributes[i+2])
                            .setNormal(transform,values[f+5],values[f+6],values[f+7]).setLineWidth(values[f+8]);
                }
            });
        }
    }
    private static final class Builder implements VertexConsumer {
        final FloatArrayList values = new FloatArrayList();
        final IntArrayList attributes = new IntArrayList();
        private int f(){if(values.isEmpty())throw new IllegalStateException("Vertex attribute without a vertex");return values.size()-9;}
        private int i(){return attributes.size()-3;}
        @Override public VertexConsumer addVertex(float x,float y,float z){
            values.add(x);values.add(y);values.add(z);values.add(0);values.add(0);values.add(0);values.add(1);values.add(0);values.add(1);
            attributes.add(-1);attributes.add(0);attributes.add(0);return this;
        }
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return setColor(a<<24|r<<16|g<<8|b);}
        @Override public VertexConsumer setColor(int color){f();attributes.set(i(),color);return this;}
        @Override public VertexConsumer setUv(float u,float v){int f=f();values.set(f+3,u);values.set(f+4,v);return this;}
        @Override public VertexConsumer setUv1(int u,int v){f();attributes.set(i()+1,(u&65535)|(v&65535)<<16);return this;}
        @Override public VertexConsumer setUv2(int u,int v){f();attributes.set(i()+2,(u&65535)|(v&65535)<<16);return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){int f=f();values.set(f+5,x);values.set(f+6,y);values.set(f+7,z);return this;}
        @Override public VertexConsumer setLineWidth(float width){values.set(f()+8,width);return this;}
    }
}
