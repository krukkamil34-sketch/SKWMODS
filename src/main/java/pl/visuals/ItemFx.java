package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import pl.visuals.mixin.ContainerScreenAccessor;

/** Wyglad przedmiotow: ramki rzadkosci, kolory enchantow, pasek wytrzymalosci, opisy, tlo nazwy, mapy, ksiazki. */
final class ItemFx {
    private static String lastName = "";
    private static long nameStart;

    private ItemFx() {}

    static int rarityColor(ItemStack stack) {
        return switch (stack.getRarity().name()) {
            case "UNCOMMON" -> 0xFFFF55;
            case "RARE" -> 0x55FFFF;
            case "EPIC" -> 0xFF55FF;
            default -> 0xFFFFFF;
        };
    }

    /** Kolor wg najwyzszego enchantu na przedmiocie; -1 gdy nic nie ma. */
    static int enchantColor(ItemStack stack) {
        var enchants = stack.get(DataComponents.ENCHANTMENTS);
        if (enchants == null || enchants.isEmpty()) return -1;
        String best = "";
        int level = -1;
        for (var entry : enchants.entrySet()) {
            if (entry.getIntValue() <= level) continue;
            level = entry.getIntValue();
            // toString() klucza jest taki sam w kazdej wersji, w przeciwienstwie do nazw metod
            String key = entry.getKey().unwrapKey().map(Object::toString).orElse("?");
            best = key.substring(key.lastIndexOf(':') + 1).replace("]", "");
        }
        if (best.contains("sharp") || best.contains("smite") || best.contains("bane") || best.contains("fire_asp"))
            return 0xFF5555;
        if (best.contains("protect") || best.contains("thorns")) return 0x5599FF;
        if (best.contains("flame") || best.contains("fire")) return 0xFF9922;
        if (best.contains("effic") || best.contains("swift") || best.contains("lunge")) return 0xFFE74C;
        if (best.contains("unbreak") || best.contains("mending")) return 0x55FF77;
        if (best.contains("fortune") || best.contains("looting")) return 0xFFAA00;
        if (best.contains("silk") || best.contains("aqua") || best.contains("respir")) return 0x55FFFF;
        if (best.contains("infin") || best.contains("power") || best.contains("punch") || best.contains("multishot"))
            return 0xAA66FF;
        if (best.contains("feather") || best.contains("depth") || best.contains("frost")) return 0x99DDFF;
        return Mth.hsvToRgb((Math.abs(best.hashCode()) % 360) / 360f, 0.65f, 1f);
    }

    private static int durabilityColor(float fraction, long now) {
        return switch (Fx.mode(DURABAR)) {
            case 1 -> Draw.accent(fraction);
            case 2 -> Draw.mix(0x6644FF, 0x44CCFF, fraction);
            case 3 -> Mth.hsvToRgb(Mth.frac((now % 3000) / 3000f + fraction * 0.4f), 0.8f, 1f);
            default -> Mth.hsvToRgb(fraction * 0.33f, 0.85f, 1f);
        };
    }

    /** Dekoracja jednego slotu; x, y to lewy gorny rog ikony 16x16. */
    static void decorate(GuiGraphics g, ItemStack stack, int x, int y, long now) {
        if (stack.isEmpty()) return;
        if (ENCHCOLOR.on) {
            int c = enchantColor(stack);
            if (c >= 0) {
                g.fill(x, y, x + 16, y + 16, Draw.argb(46, c));
                g.fill(x, y, x + 3, y + 3, Draw.argb(230, c));
            }
        }
        if (RARITYBORDER.on) {
            int rarity = ItemFx.rarityColor(stack);
            if (rarity != 0xFFFFFF) Draw.frame(g, x - 1, y - 1, 18, 18, 1, Draw.argb(220, rarity));
        }
        if (DURABAR.on && stack.isDamageableItem() && stack.getDamageValue() > 0) {
            int max = stack.getMaxDamage();
            float fraction = Mth.clamp((max - stack.getDamageValue()) / (float) max, 0f, 1f);
            int width = Math.max(1, Math.round(13 * fraction));
            g.fill(x + 2, y + 13, x + 15, y + 15, 0xFF000000);
            g.fill(x + 2, y + 13, x + 2 + width, y + 14, 0xFF000000 | durabilityColor(fraction, now));
        }
    }

    static void hotbar(GuiGraphics g, Minecraft mc, long now) {
        if (!(ENCHCOLOR.on || RARITYBORDER.on || DURABAR.on) || mc.player.isSpectator()) return;
        int w = g.guiWidth(), h = g.guiHeight();
        for (int i = 0; i < 9; i++) {
            decorate(g, mc.player.getInventory().getItem(i), w / 2 - 88 + i * 20, h - 19, now);
        }
    }

    static void container(GuiGraphics g, Screen screen, int mouseX, int mouseY) {
        if (!(ENCHCOLOR.on || RARITYBORDER.on || DURABAR.on)) return;
        if (!(screen instanceof AbstractContainerScreen<?> container)) return;
        ContainerScreenAccessor access = (ContainerScreenAccessor) container;
        int left = access.visuals$left(), top = access.visuals$top();
        long now = System.currentTimeMillis();
        boolean hovering = false;
        for (Slot slot : container.getMenu().slots) {
            int sx = left + slot.x, sy = top + slot.y;
            if (mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16 && !slot.getItem().isEmpty()) {
                hovering = true;
            }
        }
        // W 1.21.4-1.21.5 opis rysuje sie przed naszym hakiem, wiec nie zaslaniamy go ramkami
        if (hovering && !Gfx.deferredTooltips()) return;
        for (Slot slot : container.getMenu().slots) {
            if (slot.isActive()) decorate(g, slot.getItem(), left + slot.x, top + slot.y, now);
        }
    }

    // ------------------------------------------------------------------ opisy

    static void tooltip(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty() || !(TOOLTIP.on || TOOLTIPANIM.on)) return;
        long now = System.currentTimeMillis();
        int base = rarityColor(stack);
        lines.set(0, gradient(lines.get(0).getString(), base, now));
        if (TOOLTIP.on) {
            lines.add(1, gradient("━━━━━━━━━━━━━━━━", base, now));
            if (stack.isDamageableItem()) {
                int max = Math.max(1, stack.getMaxDamage());
                int percent = (max - stack.getDamageValue()) * 100 / max;
                MutableComponent line = Component.literal("Wytrzymałość: " + percent + "% ")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
                int filled = Math.round(percent / 10f);
                int color = Mth.hsvToRgb(percent / 100f * 0.33f, 0.85f, 1f);
                line.append(Component.literal("▰".repeat(filled))
                        .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))));
                line.append(Component.literal("▱".repeat(10 - filled))
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
                lines.add(line);
            }
        }
    }

    // Kazda litera osobnym kolorem: gradient motywu (Custom) i/lub przesuwajacy sie blask (Animated)
    private static MutableComponent gradient(String text, int base, long now) {
        MutableComponent out = Component.empty();
        int[] points = text.codePoints().toArray();
        for (int i = 0; i < points.length; i++) {
            float t = points.length <= 1 ? 0f : i / (float) (points.length - 1);
            int color = TOOLTIP.on ? Draw.mix(base, Draw.accent(t), 0.6f) : base;
            if (TOOLTIPANIM.on) {
                float shine = Math.max(0f, (float) Math.sin(now / 380.0 - t * 5.0));
                color = Draw.mix(color, 0xFFFFFF, shine * 0.75f);
            }
            out.append(Component.literal(new String(Character.toChars(points[i])))
                    .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))));
        }
        return out;
    }

    // ------------------------------------------------------------------ HUD

    static void hud(GuiGraphics g, Minecraft mc, long now) {
        hotbar(g, mc, now);
        if (NAMEBG.on) heldName(g, mc, now);
        if (MAPFRAME.on) mapFrame(g, mc, now);
    }

    // Zakrywa nazwe przedmiotu z gry i rysuje ja ponownie we wlasnej ramce; czas jak w grze (2 s)
    private static void heldName(GuiGraphics g, Minecraft mc, long now) {
        ItemStack held = mc.player.getMainHandItem();
        String name = held.isEmpty() ? "" : held.getHoverName().getString();
        if (!name.equals(lastName)) {
            lastName = name;
            nameStart = now;
        }
        long age = now - nameStart;
        if (name.isEmpty() || age > 2000) return;
        float fade = age > 1500 ? (2000 - age) / 500f : 1f;
        int w = g.guiWidth(), h = g.guiHeight();
        int tw = Math.max(Draw.width(name), mc.font.width(name));
        int x = (w - tw) / 2, y = h - 59 + (mc.player.isCreative() || mc.player.isSpectator() ? 14 : 0);
        int alpha = Math.round(255 * fade);
        Draw.round(g, x - 6, y - 4, tw + 12, 17, Config.get("radius") / 2,
                Draw.argb(Math.round(225 * fade), Config.get("background")));
        Draw.gradient(g, x - 4, y + 11, tw + 8, 1, alpha);
        Draw.text(g, name, x, y, Draw.argb(alpha, rarityColor(held)));
    }

    private static void mapFrame(GuiGraphics g, Minecraft mc, long now) {
        if (!mc.player.getMainHandItem().is(Items.FILLED_MAP) && !mc.player.getOffhandItem().is(Items.FILLED_MAP)) {
            return;
        }
        int w = g.guiWidth(), h = g.guiHeight();
        int bw = 112, bh = 46, x = w - bw - 8, y = h / 2 - bh / 2;
        int radius = Config.get("radius") / 2;
        Draw.round(g, x - 1, y - 1, bw + 2, bh + 2, radius + 1, Draw.argb(255, Fx.color(MAPFRAME, 0.5f)));
        Draw.round(g, x, y, bw, bh, radius, Draw.argb(235, Config.get("background")));
        Draw.gradient(g, x + radius, y, bw - radius * 2, 2, 255);
        float yaw = (((mc.player.getYRot() + 180f) % 360f) + 360f) % 360f;
        String[] points = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int text = Draw.argb(255, Config.get("text"));
        Draw.text(g, "MAPA  " + points[Math.round(yaw / 45f) % 8], x + 8, y + 7, Draw.argb(255, Draw.accent(0.2f)));
        Draw.text(g, String.format("X %.0f", mc.player.getX()), x + 8, y + 19, text);
        Draw.text(g, String.format("Z %.0f", mc.player.getZ()), x + 8, y + 31, text);
        Draw.text(g, String.format("Y %.0f", mc.player.getY()), x + 62, y + 19, text);
    }

    // ------------------------------------------------------------------ ksiazki

    static void bookBefore(GuiGraphics g, Screen screen) {
        if (!BOOKGUI.on) return;
        int w = screen.width, h = screen.height;
        int rgb = Draw.mix(Fx.color(BOOKGUI, 0.5f), 0x000000, 0.7f);
        float fade = Math.min(1f, ScreenFx.age() / 300f);
        g.fill(0, 0, w, h, Draw.argb(Math.round(150 * fade * Fx.strength(BOOKGUI)), rgb));
        Draw.edgeGlow(g, w, h, 0, Math.round(150 * fade), Math.min(w, h) / 3);
    }

    static void bookAfter(GuiGraphics g, Screen screen) {
        if (!BOOKGUI.on) return;
        int bx = (screen.width - 192) / 2;
        int accent = Draw.argb(235, Fx.color(BOOKGUI, 0.5f));
        Draw.frame(g, bx - 3, -1, 198, 196, 1, accent);
        // Zakladka zwisajaca z gory strony
        int rx = bx + 150;
        g.fill(rx, 2, rx + 8, 34, accent);
        g.fill(rx, 34, rx + 4, 38, accent);
        g.fill(rx + 4, 34, rx + 8, 36, Draw.argb(255, Config.get("background")));
        g.fill(rx + 1, 2, rx + 2, 34, Draw.argb(90, 0xFFFFFF));
    }
}
