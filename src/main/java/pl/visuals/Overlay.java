package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Pasek zdrowia, animacja slotu, liczby obrazen i powiadomienia. */
final class Overlay {
    private static float shownHealth = -1, targetHealth, lost;
    private static LivingEntity target;
    private static long targetUntil, numberStart, slotStart, noticeStart;
    private static int lastSlot = -1, lastLevel = -1;

    static void attacked(LivingEntity entity) {
        if (target != entity) targetHealth = entity.getHealth();
        target = entity;
        targetUntil = System.currentTimeMillis() + 2000;
    }

    static void tick(Minecraft mc) {
        if (target != null) {
            float health = target.getHealth();
            if (health < targetHealth) {
                lost = targetHealth - health;
                numberStart = System.currentTimeMillis();
            }
            targetHealth = health;
            if (System.currentTimeMillis() > targetUntil) target = null;
        }
    }

    static void healthBar(GuiGraphics g, Minecraft mc, Elements.Element e, boolean sample) {
        float health = sample ? 14 : mc.player.getHealth(), max = sample ? 20 : mc.player.getMaxHealth();
        shownHealth = shownHealth < 0 || sample ? health : shownHealth + (health - shownHealth) * 0.1f;
        int r = Config.get("radius") / 2;
        Draw.round(g, 0, 0, 104, 14, r, Draw.argb(e.alpha * 255 / 100, Config.get("background")));
        Draw.round(g, 2, 2, (int) (100 * Mth.clamp(shownHealth / max, 0f, 1f)), 10, r, 0xFFFFCC66);
        Draw.round(g, 2, 2, (int) (100 * Mth.clamp(health / max, 0f, 1f)), 10, r, 0xFFE0394B);
        Draw.text(g, String.format("%.1f / %.0f", health, max), 6, 3, Draw.argb(255, e.textColor()));
    }

    static void render(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();

        ItemStack held = mc.player.getMainHandItem();
        if (!held.isEmpty()) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getItem(i) != held) continue;
                if (i != lastSlot) slotStart = now;
                lastSlot = i;
            }
        }
        if (Config.Option.SLOTFX.on && lastSlot >= 0 && now - slotStart < 300) {
            float t = (now - slotStart) / 300f;
            int grow = (int) (t * 6);
            int color = ((int) (255 * (1 - t)) << 24) | Draw.accent(0);
            int x = w / 2 - 91 + lastSlot * 20 - grow, y = h - 22 - grow, size = 22 + grow * 2;
            g.fill(x, y, x + size, y + 1, color);
            g.fill(x, y + size - 1, x + size, y + size, color);
            g.fill(x, y + 1, x + 1, y + size - 1, color);
            g.fill(x + size - 1, y + 1, x + size, y + size - 1, color);
        }

        long age = now - numberStart;
        if (Config.Option.DMGNUM.on && age < 800) {
            String text = String.format("-%.1f", lost);
            int alpha = Math.max(16, (int) (255 * (1 - age / 800f)));
            g.drawString(mc.font, text, w / 2 + 12, h / 2 - 8 - (int) (age / 40), (alpha << 24) | 0xFF5555);
        }

        int level = mc.player.experienceLevel;
        if (lastLevel >= 0 && level > lastLevel) noticeStart = now;
        lastLevel = level;
        long shown = now - noticeStart;
        if (Config.Option.NOTIFY.on && shown < 2500) {
            String text = "Nowy poziom: " + level;
            int width = mc.font.width(text) + 12;
            float slide = Math.min(1f, Math.min(shown, 2500 - shown) / 250f);
            int x = w - (int) (width * slide), y = h - 40;
            g.fill(x, y, x + width, y + 16, Draw.argb(224, Config.get("background")));
            g.fill(x, y, x + 2, y + 16, Draw.argb(255, Draw.accent(0)));
            g.drawString(mc.font, text, x + 7, y + 4, 0xFFFFFFFF);
        }
    }
}
