package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Pasek zdrowia, animacja slotu, liczby obrazen, napis i powiadomienia. */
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

    static void render(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();

        if (Config.Option.WATERMARK.on) {
            String name = "SKW MODS";
            int x = w - mc.font.width(name) - 6;
            for (int i = 0; i < name.length(); i++) {
                String letter = String.valueOf(name.charAt(i));
                float hue = ((now % 3000) / 3000f + i * 0.07f) % 1f;
                g.drawString(mc.font, letter, x, h - 12, 0xFF000000 | Mth.hsvToRgb(hue, 0.7f, 1f));
                x += mc.font.width(letter);
            }
        }

        if (Config.Option.HEALTHBAR.on) {
            float health = mc.player.getHealth(), max = mc.player.getMaxHealth();
            shownHealth = shownHealth < 0 ? health : shownHealth + (health - shownHealth) * 0.1f;
            int width = 100, x = 6, y = h - 18;
            g.fill(x, y, x + width, y + 12, 0x90000000);
            g.fill(x, y, x + (int) (width * Mth.clamp(shownHealth / max, 0f, 1f)), y + 12, 0xFFFFCC66);
            g.fill(x, y, x + (int) (width * Mth.clamp(health / max, 0f, 1f)), y + 12, 0xFFE0394B);
            g.drawString(mc.font, String.format("%.1f / %.0f", health, max), x + 4, y + 2, 0xFFFFFFFF);
        }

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
            int color = ((int) (255 * (1 - t)) << 24) | 0x8B5CF6;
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
            g.fill(x, y, x + width, y + 16, 0xE0141420);
            g.fill(x, y, x + 2, y + 16, 0xFF8B5CF6);
            g.drawString(mc.font, text, x + 7, y + 4, 0xFFFFFFFF);
        }
    }
}
