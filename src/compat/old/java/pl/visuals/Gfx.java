package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Transformacje GUI dla 1.21.4-1.21.5 (PoseStack). */
final class Gfx {
    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
    }

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("skwmods", "textures/gui/title_bg.png");

    static void image(GuiGraphics g, int w, int h) {
        g.blit(RenderType::guiTextured, TEXTURE, 0, 0, 0f, 0f, w, h, w, h);
    }

    static void rotate(GuiGraphics g, float degrees) {
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(degrees));
    }

    static void scale(GuiGraphics g, float sx, float sy) {
        g.pose().scale(sx, sy, 1f);
    }

    static void pop(GuiGraphics g) {
        g.pose().popPose();
    }

    /** Od 1.21.6 opisy przedmiotow rysuja sie po calym ekranie, wiec nasze nakladki ich nie zaslaniaja. */
    static boolean deferredTooltips() {
        return false;
    }
}
