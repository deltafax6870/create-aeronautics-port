package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

/** Native textured GUI submission with frozen transforms and per-corner colours. */
public final class SimGui {
    private SimGui() {}
    public static int textColor(int color) { return (color >>> 24) == 0 ? color | 0xff000000 : color; }
    public static void gradient(GuiGraphicsExtractor graphics, Identifier texture, int x0, int y0, int x1, int y1,
            float u0, float v0, float u1, float v1, int topLeft, int bottomLeft, int bottomRight, int topRight) {
        if (x0 == x1 || y0 == y1) return;
        if (x1 < x0) {
            int x = x0; x0 = x1; x1 = x; float u = u0; u0 = u1; u1 = u;
            int c = topLeft; topLeft = topRight; topRight = c; c = bottomLeft; bottomLeft = bottomRight; bottomRight = c;
        }
        if (y1 < y0) {
            int y = y0; y0 = y1; y1 = y; float v = v0; v0 = v1; v1 = v;
            int c = topLeft; topLeft = bottomLeft; bottomLeft = c; c = topRight; topRight = bottomRight; bottomRight = c;
        }
        var image = Minecraft.getInstance().getTextureManager().getTexture(texture);
        var base = new BlitRenderState(RenderPipelines.GUI_TEXTURED,
            TextureSetup.singleTexture(image.getTextureView(), image.getSampler()), new Matrix3x2f(graphics.pose()),
            x0, y0, x1, y1, u0, u1, v0, v1, topLeft, graphics.peekScissorStack());
        graphics.submitGuiElementRenderState(new Gradient(base, topLeft, bottomLeft, bottomRight, topRight));
    }
    public static void tooltip(GuiGraphicsExtractor graphics, net.minecraft.client.gui.Font font,
            java.util.List<net.minecraft.network.chat.FormattedText> text, int mouseX, int mouseY,
            int background, int borderTop, int borderBottom) {
        if (text.isEmpty()) return;
        var lines = new java.util.ArrayList<net.minecraft.util.FormattedCharSequence>();
        for (var line : text) lines.addAll(font.split(line, Math.max(32, graphics.guiWidth() / 2)));
        int width = 0; for (var line : lines) width = Math.max(width, font.width(line));
        int height = Math.max(font.lineHeight, lines.size() * (font.lineHeight + 1) - 1);
        var position = net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE.positionTooltip(
                graphics.guiWidth(), graphics.guiHeight(), mouseX, mouseY, width, height);
        int x = position.x(), y = position.y();
        graphics.nextStratum();
        graphics.fill(x - 3, y - 3, x + width + 3, y + height + 3, background);
        graphics.fillGradient(x - 3, y - 3, x - 2, y + height + 3, borderTop, borderBottom);
        graphics.fillGradient(x + width + 2, y - 3, x + width + 3, y + height + 3, borderTop, borderBottom);
        graphics.fill(x - 3, y - 3, x + width + 3, y - 2, borderTop);
        graphics.fill(x - 3, y + height + 2, x + width + 3, y + height + 3, borderBottom);
        for (var line : lines) { graphics.text(font, line, x, y, -1, true); y += font.lineHeight + 1; }
    }
    private record Gradient(BlitRenderState base, int topLeft, int bottomLeft, int bottomRight, int topRight) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline() { return base.pipeline(); }
        @Override public TextureSetup textureSetup() { return base.textureSetup(); }
        @Override public ScreenRectangle scissorArea() { return base.scissorArea(); }
        @Override public ScreenRectangle bounds() { return base.bounds(); }
        @Override public void buildVertices(VertexConsumer out) {
            out.addVertexWith2DPose(base.pose(), base.x0(), base.y0()).setUv(base.u0(), base.v0()).setColor(topLeft);
            out.addVertexWith2DPose(base.pose(), base.x0(), base.y1()).setUv(base.u0(), base.v1()).setColor(bottomLeft);
            out.addVertexWith2DPose(base.pose(), base.x1(), base.y1()).setUv(base.u1(), base.v1()).setColor(bottomRight);
            out.addVertexWith2DPose(base.pose(), base.x1(), base.y0()).setUv(base.u1(), base.v0()).setColor(topRight);
        }
    }
}
