package pl.visuals;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final int BG = 0x90000000, WHITE = 0xFFFFFFFF;
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static final float[] PRESS = new float[7];
    private static boolean leftWas, rightWas;
    private static long flashUntil, lastFrame;

    static void flash() {
        flashUntil = System.currentTimeMillis() + 200;
    }

    static void tick() {
        long limit = System.currentTimeMillis() - 1000;
        while (!LEFT.isEmpty() && LEFT.peek() < limit) LEFT.poll();
        while (!RIGHT.isEmpty() && RIGHT.peek() < limit) RIGHT.poll();
    }

    private static boolean mouse(int button) {
        return GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), button) == GLFW.GLFW_PRESS;
    }

    // Probkowanie co klatke, zeby nie gubic szybkich klikniec
    private static void sample(long now) {
        boolean l = mouse(GLFW.GLFW_MOUSE_BUTTON_LEFT), r = mouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        if (l && !leftWas) LEFT.add(now);
        if (r && !rightWas) RIGHT.add(now);
        leftWas = l;
        rightWas = r;
    }

    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - lastFrame) / 90f);
        lastFrame = now;
        sample(now);
        if (mc.options.hideGui) return;

        if (Config.Option.HITCOLOR.on && now < flashUntil) {
            int alpha = (int) (70 * (flashUntil - now) / 200);
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), (alpha << 24) | Config.COLORS[Config.hitColor]);
        }

        int y = 6;
        if (Config.Option.FPS.on) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576, max = rt.maxMemory() / 1048576;
            y = line(g, mc, "FPS: " + mc.getFps(), y);
            y = line(g, mc, "RAM: " + used + " / " + max + " MB (" + used * 100 / max + "%)", y);
        }
        if (Config.Option.COORDS.on) y = coords(g, mc, y);
        if (Config.Option.KEYS.on) {
            int top = y + 4;
            key(g, mc, 0, "W", 28, top, 20, mc.options.keyUp.isDown(), step);
            key(g, mc, 1, "A", 6, top + 22, 20, mc.options.keyLeft.isDown(), step);
            key(g, mc, 2, "S", 28, top + 22, 20, mc.options.keyDown.isDown(), step);
            key(g, mc, 3, "D", 50, top + 22, 20, mc.options.keyRight.isDown(), step);
            key(g, mc, 4, "LPM " + LEFT.size(), 6, top + 44, 31, leftWas, step);
            key(g, mc, 5, "PPM " + RIGHT.size(), 39, top + 44, 31, rightWas, step);
            key(g, mc, 6, "SPACJA", 6, top + 66, 64, mc.options.keyJump.isDown(), step);
            y = top + 90;
        }
        if (Config.Option.SPRINT.on) y = line(g, mc, "Sprint: ON", y);
        if (Config.Option.POTION.on) {
            for (MobEffectInstance effect : mc.player.getActiveEffects()) {
                if (Effects.isFullbright(effect)) continue;
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfiniteDuration() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
                String name = effect.getEffect().value().getDisplayName().getString();
                y = line(g, mc, name + " " + (effect.getAmplifier() + 1) + "  " + time, y);
            }
        }

        Extras.render(g, mc, now);
        Overlay.render(g, mc, now);
        Fancy.render(g, mc, now);
        if (Config.Option.ARMOR.on) armor(g, mc);
        if (Config.Option.TARGET.on) target(g, mc);
        if (Config.Option.COMBO.on && Combat.combo > 0) {
            String text = "COMBO x" + Combat.combo;
            g.drawString(mc.font, text, (g.guiWidth() - mc.font.width(text)) / 2, g.guiHeight() / 2 + 16, 0xFFFFCC33);
        }
        if (Config.Option.CROSSHAIR.on && mc.options.getCameraType().isFirstPerson()) crosshair(g);
    }

    private static int coords(GuiGraphics g, Minecraft mc, int y) {
        double x = mc.player.getX(), py = mc.player.getY(), z = mc.player.getZ();
        String dir = mc.player.getDirection().getName();
        if (Config.coordStyle == 1) {
            y = line(g, mc, String.format("X: %.1f", x), y);
            y = line(g, mc, String.format("Y: %.1f", py), y);
            return line(g, mc, String.format("Z: %.1f  [%s]", z, dir), y);
        }
        y = line(g, mc, String.format("XYZ: %.0f %.0f %.0f  [%s]", x, py, z, dir), y);
        if (Config.coordStyle == 2) {
            String id = String.valueOf(mc.level.dimension());
            if (id.contains("the_nether")) y = line(g, mc, String.format("Overworld: %.0f %.0f", x * 8, z * 8), y);
            else if (id.contains("overworld")) y = line(g, mc, String.format("Nether: %.0f %.0f", x / 8, z / 8), y);
        }
        return y;
    }

    private static void armor(GuiGraphics g, Minecraft mc) {
        int x = g.guiWidth() - 22;
        int y = g.guiHeight() / 2 - 10;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack item = mc.player.getItemBySlot(slot);
            if (!item.isEmpty()) {
                g.renderItem(item, x, y);
                if (item.isDamageableItem()) {
                    int percent = (item.getMaxDamage() - item.getDamageValue()) * 100 / item.getMaxDamage();
                    int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                    String text = percent + "%";
                    g.drawString(mc.font, text, x - mc.font.width(text) - 3, y + 4, color);
                }
            }
            y += 20;
        }
    }

    private static void target(GuiGraphics g, Minecraft mc) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player p)) return;
        int w = 130, x = g.guiWidth() / 2 + 20, y = g.guiHeight() / 2 + 20;
        g.fill(x, y, x + w, y + 46, BG);
        g.drawString(mc.font, p.getName().getString(), x + 5, y + 4, WHITE);
        g.drawString(mc.font, String.format("HP: %.1f  Zbroja: %d", p.getHealth(), p.getArmorValue()),
                x + 5, y + 16, WHITE);
        g.drawString(mc.font, String.format("Dystans: %.1f", mc.player.distanceTo(p)), x + 5, y + 28, WHITE);
        float health = Math.max(0f, Math.min(1f, p.getHealth() / p.getMaxHealth()));
        g.fill(x + 5, y + 40, x + 5 + (int) ((w - 10) * health), y + 43, 0xFF55FF55);
    }

    private static void crosshair(GuiGraphics g) {
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
        int c = 0xFF000000 | Config.COLORS[Config.crosshairColor];
        if (Config.crosshairStyle == 0) {
            g.fill(x - 1, y - 1, x + 1, y + 1, c);
        } else if (Config.crosshairStyle == 1) {
            g.fill(x - 6, y, x - 2, y + 1, c);
            g.fill(x + 3, y, x + 7, y + 1, c);
            g.fill(x, y - 6, x + 1, y - 2, c);
            g.fill(x, y + 3, x + 1, y + 7, c);
        } else {
            g.fill(x - 4, y - 4, x + 5, y - 3, c);
            g.fill(x - 4, y + 4, x + 5, y + 5, c);
            g.fill(x - 4, y - 3, x - 3, y + 4, c);
            g.fill(x + 4, y - 3, x + 5, y + 4, c);
        }
    }

    private static int line(GuiGraphics g, Minecraft mc, String text, int y) {
        g.fill(4, y - 2, 10 + mc.font.width(text), y + 10, BG);
        g.drawString(mc.font, text, 7, y, WHITE);
        return y + 14;
    }

    // Plynne przejscie koloru i lekkie wcisniecie klawisza
    private static void key(GuiGraphics g, Minecraft mc, int id, String text, int x, int y, int w,
                            boolean down, float step) {
        PRESS[id] += ((down ? 1f : 0f) - PRESS[id]) * step;
        float t = PRESS[id];
        int shade = (int) (255 * t);
        int color = ((int) (0x90 + 0x40 * t) << 24) | (shade << 16) | (shade << 8) | shade;
        int in = Math.round(t);
        g.fill(x + in, y + in, x + w - in, y + 20 - in, color);
        g.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + 6, t > 0.5f ? 0xFF000000 : WHITE, false);
    }
}
