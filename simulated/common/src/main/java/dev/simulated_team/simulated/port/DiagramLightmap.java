package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Diagram-only lightmaps; the texture manager owns storage and the caller's lightmap is never modified. */
public final class DiagramLightmap implements AutoCloseable {
    private static final ThreadLocal<GpuTextureView> ACTIVE = new ThreadLocal<>();
    private static DynamicTexture terrain, features;
    private final GpuTextureView previous = ACTIVE.get();
    private boolean closed;
    private DiagramLightmap(boolean dim) {
        RenderSystem.assertOnRenderThread();
        DynamicTexture texture = dim ? terrain : features;
        if (!live(texture)) {
            texture = create(dim ? .65f : 1f);
            Minecraft.getInstance().getTextureManager().register(Identifier.fromNamespaceAndPath("simulated", dim ? "diagram_lightmap_terrain" : "diagram_lightmap_features"), texture);
            if (dim) terrain = texture; else features = texture;
        }
        ACTIVE.set(texture.getTextureView());
    }
    private static boolean live(DynamicTexture texture) {
        if (texture == null) return false;
        try { return !texture.getTexture().isClosed(); }
        catch (IllegalStateException closed) { return false; }
    }
    public static DiagramLightmap open(boolean dim) { return new DiagramLightmap(dim); }
    public static GpuTextureView current() { return ACTIVE.get(); }
    private static float clamp(float value) { return Math.clamp(value, 0, 1); }
    private static float gamma(float value) { float inverse = 1-value; return 1-inverse*inverse*inverse*inverse; }
    private static DynamicTexture create(float multiplier) {
        NativeImage image = new NativeImage(16, 16, true);
        try {
            for (int block=0;block<16;block++) {
                float f=block/15f, brightness=f/(4-3*f)*.6f+.15f;
                float red=brightness, green=brightness*((brightness*.6f+.4f)*.6f+.4f), blue=brightness*(brightness*brightness*.6f+.4f);
                red=clamp(red*.75f+.99f*.25f); green=clamp(green*.75f+1.12f*.25f); blue=clamp(blue*.75f+1f*.25f);
                red=clamp((red+(gamma(red)-red)*.55f)*.96f+.75f*.04f);
                green=clamp((green+(gamma(green)-green)*.55f)*.96f+.75f*.04f);
                blue=clamp((blue+(gamma(blue)-blue)*.55f)*.96f+.75f*.04f);
                int color=0xff000000 | (int)(red*255*multiplier)<<16 | (int)(green*255*multiplier)<<8 | (int)(blue*255*multiplier);
                for(int sky=0;sky<16;sky++)image.setPixel(block,sky,color);
            }
            return new DynamicTexture(() -> "Diagram lightmap", image);
        } catch(Throwable failure) {image.close();throw failure;}
    }
    @Override public void close() {
        if (closed) return; closed=true;
        if(previous == null)ACTIVE.remove();else ACTIVE.set(previous);
    }
}
