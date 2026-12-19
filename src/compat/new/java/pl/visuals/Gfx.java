package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;

/** Transformacje GUI dla 1.21.6+ (Matrix3x2fStack). */
final class Gfx {
    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
    }

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("skwmods", "textures/gui/title_bg.png");

    static void image(GuiGraphics g, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0f, 0f, w, h, w, h);
    }

    static void rotate(GuiGraphics g, float degrees) {
        g.pose().rotate((float) Math.toRadians(degrees));
    }

    static void scale(GuiGraphics g, float sx, float sy) {
        g.pose().scale(sx, sy);
    }

    static void pop(GuiGraphics g) {
        g.pose().popMatrix();
    }

    /** Od 1.21.6 opisy przedmiotow rysuja sie po calym ekranie, wiec nasze nakladki ich nie zaslaniaja. */
    static boolean deferredTooltips() {
        return true;
    }
}
