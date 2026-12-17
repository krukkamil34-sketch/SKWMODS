package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;

/** Transformacje GUI dla 1.21.6+ (Matrix3x2fStack). */
final class Gfx {
    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
    }

    static void pop(GuiGraphics g) {
        g.pose().popMatrix();
    }
}
