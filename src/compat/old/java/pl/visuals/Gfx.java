package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;

/** Transformacje GUI dla 1.21.4-1.21.5 (PoseStack). */
final class Gfx {
    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
    }

    static void pop(GuiGraphics g) {
        g.pose().popPose();
    }
}
