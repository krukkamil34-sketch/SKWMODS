package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Nakladki na ekran. */
final class Extras {
    static void render(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();

        if (Config.Option.DAMAGE.on && now < Effects.damageUntil) {
            int alpha = (int) (100 * (Effects.damageUntil - now) / 350);
            g.fill(0, 0, w, h, (alpha << 24) | 0xCC0000);
        }
        if (Config.Option.DURABILITY.on && lowDurability(mc) && now / 400 % 2 == 0) {
            String text = "UWAGA! Przedmiot zaraz się zniszczy";
            g.drawString(mc.font, text, (w - mc.font.width(text)) / 2, h - 70, 0xFFFF5555);
        }
        if (Config.Option.TOTEMANIM.on) totem(g, w / 2, h / 2, now - Effects.totemStart);
        if (Config.Option.SCREENSHOT.on) screenshot(g, w, h, now - Effects.screenshotStart);
    }

    private static boolean lowDurability(Minecraft mc) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack item = mc.player.getItemBySlot(slot);
            if (item.isDamageableItem()
                    && (item.getMaxDamage() - item.getDamageValue()) * 10 < item.getMaxDamage()) return true;
        }
        return false;
    }

    private static void totem(GuiGraphics g, int cx, int cy, long age) {
        if (age < 0 || age > 1500) return;
        float t = age / 1500f;
        ItemStack icon = new ItemStack(Items.TOTEM_OF_UNDYING);
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12 + t * 4;
            int r = 20 + (int) (t * 140);
            g.renderItem(icon, cx + (int) (Math.cos(a) * r) - 8, cy + (int) (Math.sin(a) * r) - 8);
        }
        g.fill(0, 0, g.guiWidth(), g.guiHeight(), ((int) (60 * (1 - t)) << 24) | 0xFFCC33);
    }

    private static void screenshot(GuiGraphics g, int w, int h, long age) {
        // Start z opoznieniem, zeby efekt nie trafil na sam screenshot
        if (age < 100 || age > 600) return;
        float t = (age - 100) / 500f;
        int color = ((int) (220 * (1 - t)) << 24) | 0xFFFFFF;
        int b = 2 + (int) (t * 14);
        g.fill(0, 0, w, b, color);
        g.fill(0, h - b, w, h, color);
        g.fill(0, b, b, h - b, color);
        g.fill(w - b, b, w, h - b, color);
    }
}
