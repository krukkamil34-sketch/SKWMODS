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

    static void gradient(GuiGraphics g, int x, int y, int w, int h, int alpha) {
        for (int i = 0; i < w; i += 2) {
            g.fill(x + i, y, x + Math.min(w, i + 2), y + h, argb(alpha, accent(i / (float) w)));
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
