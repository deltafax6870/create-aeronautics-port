package dev.simulated_team.simulated.port;

import net.createmod.catnip.api.client.gui.AbstractSimiScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;

/** Centered mod windows with explicit translation of current input events. */
public abstract class SimScreen extends AbstractSimiScreen {
    protected int guiLeft;
    protected int guiTop;
    private int windowWidth;
    private int windowHeight;
    private int windowOffsetX, windowOffsetY;
    private MouseButtonEvent activeMouseEvent;
    private boolean doubleClick;

    protected SimScreen() { super(Component.empty()); }
    protected SimScreen(Component title) { super(title); }
    protected void setWindowSize(int width, int height) { windowWidth = width; windowHeight = height; }
    protected void setWindowOffset(int x, int y) { windowOffsetX = x; windowOffsetY = y; }
    @Override protected void init() {
        guiLeft = (width - windowWidth) / 2 + windowOffsetX;
        guiTop = (height - windowHeight) / 2 + windowOffsetY;
        super.init();
    }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        renderWindowBackground(graphics, mouseX, mouseY, partialTick);
        renderWindow(graphics, mouseX, mouseY, partialTick);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderWindowForeground(graphics, mouseX, mouseY, partialTick);
    }
    // Submit the background with the window to retain its original draw ordering.
    @Override public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float partial) {}
    public void renderBackground(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        super.extractBackground(graphics, x, y, partial);
    }
    protected void renderWindowBackground(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        renderBackground(graphics, x, y, partial);
    }
    protected void renderWindowForeground(GuiGraphicsExtractor graphics, int x, int y, float partial) {}
    public void render(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        extractRenderState(graphics, x, y, partial);
    }
    protected static boolean hasControlDown() { return net.minecraft.client.Minecraft.getInstance().hasControlDown(); }
    protected static boolean hasShiftDown() { return net.minecraft.client.Minecraft.getInstance().hasShiftDown(); }
    protected static boolean hasAltDown() { return net.minecraft.client.Minecraft.getInstance().hasAltDown(); }
    protected abstract void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);
    @Override public boolean keyPressed(KeyEvent event) { return keyPressed(event.key(), event.scancode(), event.modifiers()); }
    public boolean keyPressed(int key, int scan, int modifiers) { return super.keyPressed(new KeyEvent(key, scan, modifiers)); }
    @Override public boolean keyReleased(KeyEvent event) { return keyReleased(event.key(), event.scancode(), event.modifiers()); }
    public boolean keyReleased(int key, int scan, int modifiers) { return super.keyReleased(new KeyEvent(key, scan, modifiers)); }
    private MouseButtonEvent mouse(double x, double y, int button) {
        return activeMouseEvent == null ? new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)) : activeMouseEvent;
    }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        var previous = activeMouseEvent;
        boolean previousDoubleClick = this.doubleClick;
        activeMouseEvent = event; this.doubleClick = doubleClick;
        try { return mouseClicked(event.x(), event.y(), event.button()); }
        finally { activeMouseEvent = previous; this.doubleClick = previousDoubleClick; }
    }
    public boolean mouseClicked(double x, double y, int button) { return super.mouseClicked(mouse(x, y, button), doubleClick); }
    @Override public boolean mouseReleased(MouseButtonEvent event) {
        var previous = activeMouseEvent; activeMouseEvent = event;
        try { return mouseReleased(event.x(), event.y(), event.button()); }
        finally { activeMouseEvent = previous; }
    }
    public boolean mouseReleased(double x, double y, int button) { return super.mouseReleased(mouse(x, y, button)); }
    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        var previous = activeMouseEvent; activeMouseEvent = event;
        try { return mouseDragged(event.x(), event.y(), event.button(), dx, dy); }
        finally { activeMouseEvent = previous; }
    }
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) { return super.mouseDragged(mouse(x, y, button), dx, dy); }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) { return mouseScrolled(x, y, vertical); }
    public boolean mouseScrolled(double x, double y, double delta) { return super.mouseScrolled(x, y, 0, delta); }
}
