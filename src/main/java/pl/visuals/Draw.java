package pl.visuals;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.Mth;

/** Kolory motywu, zaokraglone prostokaty i tekst. */
final class Draw {
    private static final Map<String, Component> UNICODE = new HashMap<>();

    static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int gr = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (gr << 8) | bl;
    }

    /** Kolor akcentu zalezny od trybu; offset 0..1 to pozycja w gradiencie. */
    static int accent(float offset) {
        float time = (System.currentTimeMillis() % 4000) / 4000f * Config.get("animSpeed") / 100f;
        int main = Config.get("main"), second = Config.get("second");
        if (Config.Option.COLORBLIND.on) {
            int[] pair = Fx.safePalette();
            main = pair[0];
            second = pair[1];
        }
        return switch (Config.get("mode")) {
            case 1 -> mix(main, second, Math.max(0f, Math.min(1f, offset)));
            case 2 -> mix(main, second, 0.5f + 0.5f * Mth.sin((offset + time) * 6.2832f));
            case 3 -> Mth.hsvToRgb(Mth.frac(offset + time), 0.75f, 1f);
            case 4 -> Mth.hsvToRgb(Mth.frac(time), 0.85f, 1f);
            default -> main;
        };
    }

    static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    static final String[] HUD_STYLES = {"Klasyczny", "Szkło", "Akcent", "Bez tła"};

    /** Tlo elementu HUD w wybranym stylu (Ustawienia: Styl HUD). alphaPercent 0..100. */
    static void panel(GuiGraphics g, int x, int y, int w, int h, int alphaPercent) {
        int radius = Config.get("radius") / 2, bg = Config.get("background"), a = alphaPercent * 255 / 100;
        switch (Config.get("hudstyle")) {
            case 1 -> {
                round(g, x, y, w, h, radius, argb(Math.min(255, a + 60), accent(0f)));
                round(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1), argb(a, bg));
                g.fill(x + radius + 1, y + 1, x + w - radius - 1, y + 2, argb(Math.min(70, a / 2), 0xFFFFFF));
            }
            case 2 -> {
                round(g, x, y, w, h, radius, argb(a, bg));
                for (int i = 1; i < h - 1; i += 2) {
                    g.fill(x, y + i, x + 2, Math.min(y + h - 1, y + i + 2), argb(255, accent(i / (float) h)));
                }
            }
            case 3 -> { }
            default -> round(g, x, y, w, h, radius, argb(a, bg));
        }
    }

    /** Mala gwiazdka 7x7 (ulubione), rysowana pikselami, zeby nie zalezec od czcionki. */
    static void star(GuiGraphics g, int x, int y, int color) {
        String[] rows = {"...#...", "...#...", "#######", ".#####.", "..###..", ".##.##.", ".#...#."};
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < 7; c++) if (rows[r].charAt(c) == '#') g.fill(x + c, y + r, x + c + 1, y + r + 1, color);
        }
    }

    static void gradient(GuiGraphics g, int x, int y, int w, int h, int alpha) {
        for (int i = 0; i < w; i += 2) {
            g.fill(x + i, y, x + Math.min(w, i + 2), y + h, argb(alpha, accent(i / (float) w)));
        }
    }

    /** Pionowe przejscie przezroczystosci (od alphaTop do alphaBottom), pasami po 2 px. */
    static void vfade(GuiGraphics g, int x, int y, int w, int h, int rgb, int alphaTop, int alphaBottom) {
        if (w <= 0 || h <= 0) return;
        for (int i = 0; i < h; i += 2) {
            float t = h <= 1 ? 0f : i / (float) (h - 1);
            int a = Math.round(alphaTop + (alphaBottom - alphaTop) * t);
            if (a <= 0) continue;
            g.fill(x, y + i, x + w, y + Math.min(h, i + 2), argb(a, rgb));
        }
    }

    /** Pas rozmyty z obu stron: 0 -> alpha -> 0. */
    static void band(GuiGraphics g, int x, int y, int w, int h, int rgb, int alpha) {
        vfade(g, x, y, w, h / 2, rgb, 0, alpha);
        vfade(g, x, y + h / 2, w, h - h / 2, rgb, alpha, 0);
    }

    static void frame(GuiGraphics g, int x, int y, int w, int h, int t, int color) {
        g.fill(x, y, x + w, y + t, color);
        g.fill(x, y + h - t, x + w, y + h, color);
        g.fill(x, y + t, x + t, y + h - t, color);
        g.fill(x + w - t, y + t, x + w, y + h - t, color);
    }

    /** Poswiata od krawedzi ekranu do srodka; maxAlpha przy samej krawedzi. */
    static void edgeGlow(GuiGraphics g, int w, int h, int rgb, int maxAlpha, int size) {
        int step = 3;
        size = Math.min(size, Math.min(w, h) / 2 - step);
        for (int i = 0; i < size; i += step) {
            float t = 1f - i / (float) size;
            int a = Math.round(maxAlpha * t * t);
            if (a <= 0) continue;
            int c = argb(a, rgb);
            g.fill(i, i, w - i, i + step, c);
            g.fill(i, h - i - step, w - i, h - i, c);
            g.fill(i, i + step, i + step, h - i - step, c);
            g.fill(w - i - step, i + step, w - i, h - i - step, c);
        }
    }

    /** Kwadrat rysowany od rogu: kilka nalozonych daje ciemniejszy rog. */
    static void corners(GuiGraphics g, int w, int h, int size, int step, int color) {
        for (int s = size; s > 0; s -= step) {
            g.fill(0, 0, s, s, color);
            g.fill(w - s, 0, w, s, color);
            g.fill(0, h - s, s, h, color);
            g.fill(w - s, h - s, w, h, color);
        }
    }

    static Component component(String text) {
        if (!Config.Option.FONT.on) return Component.literal(text);
        if (UNICODE.size() > 500) UNICODE.clear();
        return UNICODE.computeIfAbsent(text, t -> {
            // Przez JSON, bo klasy czcionek roznia sie miedzy wersjami
            JsonObject json = new JsonObject();
            json.addProperty("text", t);
            json.addProperty("font", "minecraft:uniform");
            return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json).result()
                    .orElse(Component.literal(t));
        });
    }

    static int width(String text) {
        return Minecraft.getInstance().font.width(component(text));
    }

    static void text(GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, component(text), x, y, color);
    }

    /** Tekst w skali z ustawien, przyciety do podanej szerokosci. */
    static void label(GuiGraphics g, String text, int x, int y, int maxWidth, int color) {
        float scale = Config.get("textScale") / 100f;
        String shown = text;
        while (!shown.isEmpty() && width(shown) * scale > maxWidth) shown = shown.substring(0, shown.length() - 1);
        Gfx.push(g, x, y + 4 - 4 * scale, scale);
        text(g, shown, 0, 0, color);
        Gfx.pop(g);
    }
}
