package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Blask enchantow, pasek XP, osiagniecia i ozdoby ekranow menu. */
public final class Fancy {
    private static long advancementStart;
    public static float landKick;

    public static void advancement() {
        advancementStart = System.currentTimeMillis();
    }

    static int rainbow(long now, float offset, int alpha) {
        return (alpha << 24) | Mth.hsvToRgb(((now % 3000) / 3000f + offset) % 1f, 0.8f, 1f);
    }

    static void render(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();
        if (Config.Option.ENCHGLOW.on) {
            for (int i = 0; i < 9; i++) {
                ItemStack item = mc.player.getInventory().getItem(i);
                if (!item.isEmpty() && item.hasFoil()) {
                    int x = w / 2 - 90 + i * 20, y = h - 20;
                    int color = rainbow(now, i * 0.1f, 255);
                    g.fill(x, y + 17, x + 18, y + 19, color);
                    g.fill(x, y - 1, x + 18, y, color);
                }
            }
        }
        if (Config.Option.XPBAR.on && mc.player.experienceProgress > 0 && !mc.player.getAbilities().instabuild) {
            int filled = (int) (182 * mc.player.experienceProgress);
            int shine = (int) (now / 8 % 222) - 40;
            int from = Math.max(0, shine), to = Math.min(filled, shine + 24);
            if (to > from) g.fill(w / 2 - 91 + from, h - 29, w / 2 - 91 + to, h - 24, 0x80FFFFFF);
        }
        long age = now - advancementStart;
        if (Config.Option.ADVFX.on && age >= 0 && age < 2000) {
            float t = age / 2000f;
            for (int i = 0; i < 40; i++) {
                int x = (i * 97 + 13) % Math.max(1, w);
                int y = (int) (t * (h * 0.6f) + (i * 37) % 50) - 20;
                g.fill(x, y, x + 3, y + 3, rainbow(now, i * 0.05f, (int) (255 * (1 - t))));
            }
        }
    }

    // Ramka wokol ekwipunku i skrzyn
    static void frame(GuiGraphics g, long now) {
        int w = g.guiWidth(), h = g.guiHeight();
        Draw.gradient(g, 0, 0, w, 2, 255);
        Draw.gradient(g, 0, h - 2, w, 2, 255);
    }

    static void decorate(GuiGraphics g, long now, boolean title) {
        int w = g.guiWidth(), h = g.guiHeight();
        for (int x = 0; x < w; x += 4) {
            int color = rainbow(now, x / (float) w, 255);
            g.fill(x, 0, x + 4, 2, color);
            g.fill(x, h - 2, x + 4, h, color);
        }
        for (int i = 0; i < (title ? 30 : 18); i++) {
            int x = (i * 131 + 7) % Math.max(1, w);
            int y = h - (int) ((now / (20 + i % 5 * 6) + i * 53) % Math.max(1, h));
            g.fill(x, y, x + 2, y + 2, rainbow(now, i * 0.08f, 120));
        }
    }
}
