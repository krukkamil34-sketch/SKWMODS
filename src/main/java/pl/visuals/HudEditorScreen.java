package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Przeciaganie elementow HUD mysza i zmiana ich wygladu. */
public class HudEditorScreen extends ThemedScreen {
    private final Screen parent;
    private Elements.Element selected, dragged;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (selected != null) {
            selected.scale = Math.max(50, Math.min(300, selected.scale + (int) Math.signum(vertical) * 10));
        }
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        input(mouseX, mouseY);
        Elements.render(g, minecraft, true);

        int barW = Math.min(width - 8, 360), barX = (width - barW) / 2, barY = height / 2 - 30;
        boolean overBar = hovered(barX, barY, barW, 62);

        for (Elements.Element e : Elements.ALL) {
            if (e.w == 0) continue;
            int w = e.pixelWidth(), h = e.pixelHeight();
            boolean over = hovered(e.drawX, e.drawY, w, h);
            if (e == selected || over) {
                outline(g, e.drawX - 1, e.drawY - 1, w + 2, h + 2, Draw.argb(255, Draw.accent(0.5f)));
            }
            if (click && over && !overBar && dragged == null) {
                selected = dragged = e;
                offsetX = mouseX - e.drawX;
                offsetY = mouseY - e.drawY;
                click = false;
            }
        }
        if (dragged != null) {
            if (mouseDown) {
                int w = dragged.pixelWidth(), h = dragged.pixelHeight();
                int nx = mouseX - offsetX, ny = mouseY - offsetY;
                if (nx != dragged.drawX || ny != dragged.drawY) {
                    dragged.x = Math.max(0f, Math.min(1f, nx / (float) Math.max(1, width - w)));
                    dragged.y = Math.max(0f, Math.min(1f, ny / (float) Math.max(1, height - h)));
                }
            } else {
                dragged = null;
                Config.save();
            }
        }
        toolbar(g, barX, barY, barW);
    }

    private void toolbar(GuiGraphics g, int x, int y, int w) {
        Draw.round(g, x, y, w, 62, Config.get("radius"),
                Draw.argb(Config.get("opacity") * 255 / 100, Config.get("background")));
        String title = selected == null ? "HUD Editor: przeciągnij element, aby go przesunąć"
                : selected.option.label + " · kółko myszy zmienia rozmiar";
        Draw.label(g, title, x + 8, y + 7, w - 16, Draw.argb(255, Draw.accent(0.3f)));

        int text = Config.get("text"), bw = (w - 16 - 12) / 4;
        Elements.Element e = selected;
        if (e != null) {
            int d = button(g, "Rozmiar " + e.scale + "%", x + 8, y + 20, bw, text);
            if (d != 0) e.scale = Math.max(50, Math.min(300, e.scale + d * 10));
            d = button(g, Elements.PALETTE_NAMES[e.color], x + 8 + (bw + 4), y + 20, bw, e.textColor());
            if (d != 0) e.color = Math.floorMod(e.color + d, Elements.PALETTE.length);
            d = button(g, "Tło " + e.alpha + "%", x + 8 + (bw + 4) * 2, y + 20, bw, text);
            if (d != 0) e.alpha = Math.floorMod(e.alpha + d * 10, 110);
            if (button(g, "Ukryj", x + 8 + (bw + 4) * 3, y + 20, bw, 0xF87171) != 0) {
                e.option.on = false;
                selected = null;
            }
        }
        int d = button(g, "Odstępy " + Config.get("spacing"), x + 8, y + 40, bw, text);
        if (d != 0) Config.set("spacing", Math.floorMod(Config.get("spacing") + d, 11));
        if (button(g, "Reset pozycji", x + 8 + (bw + 4), y + 40, bw * 2 + 4, text) != 0) {
            Elements.reset();
            selected = null;
        }
        if (button(g, "Gotowe", x + 8 + (bw + 4) * 3, y + 40, bw, Config.get("highlight")) != 0) onClose();
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }
}
