package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** Collects legacy pixel-art quads into one immutable native deferred GUI element. */
public final class SimGuiQuadBatch {
    private final FloatArrayList positions = new FloatArrayList();
    private final IntArrayList colors = new IntArrayList();
    private final Vector3f scratch = new Vector3f();
    public SimGuiQuadBatch addVertex(Matrix4fc pose, float x, float y, float z) {
        pose.transformPosition(x,y,z,scratch);
        positions.add(scratch.x); positions.add(scratch.y); colors.add(-1); return this;
    }
    public SimGuiQuadBatch setColor(int color) { colors.set(colors.size()-1,color); return this; }
    public void submit(GuiGraphicsExtractor graphics) {
        if (colors.isEmpty()) return;
        if ((colors.size() & 3) != 0) throw new IllegalStateException("GUI quad batch contains incomplete geometry");
        float[] points = positions.toFloatArray(); int[] tint = colors.toIntArray();
        float x0=Float.POSITIVE_INFINITY,y0=x0,x1=Float.NEGATIVE_INFINITY,y1=x1;
        for(int i=0;i<points.length;i+=2) {x0=Math.min(x0,points[i]);x1=Math.max(x1,points[i]);y0=Math.min(y0,points[i+1]);y1=Math.max(y1,points[i+1]);}
        var scissor = graphics.peekScissorStack();
        var bounds = new ScreenRectangle((int)Math.floor(x0),(int)Math.floor(y0),(int)Math.ceil(x1)-(int)Math.floor(x0),(int)Math.ceil(y1)-(int)Math.floor(y0));
        if(scissor!=null)bounds=bounds.intersection(scissor);
        graphics.submitGuiElementRenderState(new Geometry(points,tint,scissor,bounds));
    }
    private record Geometry(float[] points,int[] colors,ScreenRectangle scissorArea,ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline(){return RenderPipelines.GUI;}
        @Override public TextureSetup textureSetup(){return TextureSetup.noTexture();}
        @Override public void buildVertices(VertexConsumer vertices){
            for(int i=0;i<colors.length;i++)vertices.addVertex(points[i*2],points[i*2+1],0).setColor(colors[i]);
        }
    }
}
