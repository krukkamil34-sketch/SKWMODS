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

    private static final int BAR_H = 62, SNAP = 5;
    private float barY = -1;
    // Prowadnice pokazywane podczas przeciagania: pozycja linii pionowej i poziomej albo -1
    private int guideX = -1, guideY = -1;

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        input(mouseX, mouseY);
        Elements.render(g, minecraft, true);

        // Panel narzedzi stoi po przeciwnej stronie ekranu niz wybrany element, zeby go nie zaslaniac
        int barW = Math.min(width - 8, 360), barX = (width - barW) / 2;
        Elements.Element focus = dragged != null ? dragged : selected;
        boolean top = focus != null && focus.drawY + focus.pixelHeight() / 2 > height / 2;
        int targetY = top ? 6 : height - BAR_H - 6;
        if (barY < 0) barY = targetY;
        barY += (targetY - barY) * 0.3f;
        int barTop = Math.round(barY);
        boolean overBar = hovered(barX, barTop, barW, BAR_H);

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
        guideX = guideY = -1;
        if (dragged != null) {
            if (mouseDown) {
                int w = dragged.pixelWidth(), h = dragged.pixelHeight();
                int nx = mouseX - offsetX, ny = mouseY - offsetY;
                // Przyciaganie do srodka i do krawedzi ekranu (margines 4 px jak w ukladzie automatycznym)
                if (Math.abs(nx + w / 2 - width / 2) <= SNAP) {
                    nx = width / 2 - w / 2;
                    guideX = width / 2;
                } else if (Math.abs(nx - 4) <= SNAP) {
                    nx = 4;
                    guideX = 4;
                } else if (Math.abs(nx + w - (width - 4)) <= SNAP) {
                    nx = width - 4 - w;
                    guideX = width - 4;
                }
                if (Math.abs(ny + h / 2 - height / 2) <= SNAP) {
                    ny = height / 2 - h / 2;
                    guideY = height / 2;
                } else if (Math.abs(ny - 4) <= SNAP) {
                    ny = 4;
                    guideY = 4;
                } else if (Math.abs(ny + h - (height - 4)) <= SNAP) {
                    ny = height - 4 - h;
                    guideY = height - 4;
                }
                if (nx != dragged.drawX || ny != dragged.drawY) {
                    dragged.x = Math.max(0f, Math.min(1f, nx / (float) Math.max(1, width - w)));
                    dragged.y = Math.max(0f, Math.min(1f, ny / (float) Math.max(1, height - h)));
                }
            } else {
                dragged = null;
                Config.save();
            }
        }
        int guide = Draw.argb(150, Draw.accent(0.5f));
        if (guideX >= 0) g.fill(guideX, 0, guideX + 1, height, guide);
        if (guideY >= 0) g.fill(0, guideY, width, guideY + 1, guide);
        toolbar(g, barX, barTop, barW);
    }

    private void toolbar(GuiGraphics g, int x, int y, int w) {
        int radius = Config.get("radius");
        Draw.round(g, x - 1, y - 1, w + 2, BAR_H + 2, radius + 1, Draw.argb(200, Draw.accent(0.5f)));
        Draw.round(g, x, y, w, BAR_H, radius, Draw.argb(Math.max(200, Config.get("opacity") * 255 / 100),
                Config.get("background")));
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
        } else {
            Draw.label(g, "Kliknij element, aby zmienić rozmiar, kolor i tło. Linie pomocnicze: środek i krawędzie.",
                    x + 8, y + 24, w - 16, Draw.argb(255, Draw.mix(text, Config.get("background"), 0.4f)));
        }
        int d = button(g, "Odstępy " + Config.get("spacing"), x + 8, y + 40, bw, text);
        if (d != 0) Config.set("spacing", Math.floorMod(Config.get("spacing") + d, 11));
        d = button(g, "Styl: " + Draw.HUD_STYLES[Config.get("hudstyle")], x + 8 + (bw + 4), y + 40, bw, text);
        if (d != 0) Config.set("hudstyle", Math.floorMod(Config.get("hudstyle") + d, Draw.HUD_STYLES.length));
        if (button(g, "Reset pozycji", x + 8 + (bw + 4) * 2, y + 40, bw, text) != 0) {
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
