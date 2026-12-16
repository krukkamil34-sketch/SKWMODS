package pl.visuals;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Kompas, informacje w prawym gornym rogu i nakladki na ekran. */
final class Extras {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] POINTS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    static void render(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();

        if (Config.Option.DAMAGE.on && now < Effects.damageUntil) {
            int alpha = (int) (100 * (Effects.damageUntil - now) / 350);
            g.fill(0, 0, w, h, (alpha << 24) | 0xCC0000);
        }
        if (Config.Option.COMPASS.on) compass(g, mc);

        int y = 6;
        if (Config.Option.CLOCK.on) y = right(g, mc, "Godzina: " + LocalTime.now().format(CLOCK), y);
        if (Config.Option.PING.on && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = right(g, mc, "Ping: " + info.getLatency() + " ms", y);
        }
        if (Config.Option.BIOME.on) y = right(g, mc, "Biom: " + biome(mc), y);
        if (Config.Option.WORLDTIME.on) {
            long t = mc.level.getDayTime();
            long hour = (t / 1000 + 6) % 24, minute = (t % 1000) * 60 / 1000;
            y = right(g, mc, String.format("Dzień %d, %02d:%02d", t / 24000 + 1, hour, minute), y);
        }
        if (Config.Option.WEATHER.on) {
            String weather = mc.level.isThundering() ? "Burza" : mc.level.isRaining() ? "Deszcz" : "Czysto";
            y = right(g, mc, "Pogoda: " + weather, y);
        }
        if (Config.Option.ARROWS.on || Config.Option.TOTEMS.on) {
            int arrows = 0, totems = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack item = mc.player.getInventory().getItem(i);
                if (item.is(Items.ARROW) || item.is(Items.SPECTRAL_ARROW) || item.is(Items.TIPPED_ARROW)) {
                    arrows += item.getCount();
                }
                if (item.is(Items.TOTEM_OF_UNDYING)) totems += item.getCount();
            }
            if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) && totems == 0) totems = 1;
            if (Config.Option.ARROWS.on) y = right(g, mc, "Strzały: " + arrows, y);
            if (Config.Option.TOTEMS.on) right(g, mc, "Totemy: " + totems, y);
        }
        if (Config.Option.DURABILITY.on && lowDurability(mc) && now / 400 % 2 == 0) {
            String text = "UWAGA! Przedmiot zaraz się zniszczy";
            g.drawString(mc.font, text, (w - mc.font.width(text)) / 2, h - 70, 0xFFFF5555);
        }
        if (Config.Option.TOTEMANIM.on) totem(g, w / 2, h / 2, now - Effects.totemStart);
        if (Config.Option.SCREENSHOT.on) screenshot(g, w, h, now - Effects.screenshotStart);
    }

    private static int right(GuiGraphics g, Minecraft mc, String text, int y) {
        int x = g.guiWidth() - mc.font.width(text) - 7;
        g.fill(x - 3, y - 2, g.guiWidth() - 4, y + 10, 0x90000000);
        g.drawString(mc.font, text, x, y, 0xFFFFFFFF);
        return y + 14;
    }

    private static void compass(GuiGraphics g, Minecraft mc) {
        int center = g.guiWidth() / 2;
        float yaw = ((mc.player.getYRot() % 360) + 360) % 360;
        g.fill(center - 80, 4, center + 80, 18, 0x90000000);
        for (int i = 0; i < POINTS.length; i++) {
            float diff = ((i * 45 - yaw + 540) % 360) - 180;
            int x = center + Math.round(diff * 1.1f);
            int half = mc.font.width(POINTS[i]) / 2;
            if (Math.abs(x - center) <= 80 - half - 2) {
                g.drawString(mc.font, POINTS[i], x - half, 7, "N".equals(POINTS[i]) ? 0xFFFF5555 : 0xFFFFFFFF);
            }
        }
        g.fill(center, 18, center + 1, 22, 0xFFFFCC33);
    }

    // toString() klucza jest taki sam w kazdej wersji, w przeciwienstwie do nazw metod
    private static String biome(Minecraft mc) {
        String key = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(Object::toString).orElse("?");
        return key.substring(key.lastIndexOf(':') + 1).replace("]", "").replace('_', ' ');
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
