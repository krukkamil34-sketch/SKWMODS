package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;

/** Tlo i napis SKW MODS na ekranie tytulowym. */
final class TitleArt {
    static final int IMAGE_W = 870, IMAGE_H = 532;

    static void background(GuiGraphics g) {
        int w = g.guiWidth(), h = g.guiHeight();
        // "Cover": obraz wypelnia caly ekran, nadmiar jest przyciety
        float scale = Math.max(w / (float) IMAGE_W, h / (float) IMAGE_H);
        Gfx.push(g, (w - IMAGE_W * scale) / 2f, (h - IMAGE_H * scale) / 2f, scale);
        Gfx.image(g, IMAGE_W, IMAGE_H);
        Gfx.pop(g);
        g.fill(0, 0, w, h, 0x30000000);
    }

    static void title(GuiGraphics g) {
        int w = g.guiWidth();
        float scale = Math.max(2f, Math.min(5f, w / 180f));
        String name = "SKW MODS";
        Gfx.push(g, (w - Draw.width(name) * scale) / 2f, 26, scale);
        Draw.text(g, name, 0, 0, 0xFF3B9BFF);
        Gfx.pop(g);
    }
}
