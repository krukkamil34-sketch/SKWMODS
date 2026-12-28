package pl.visuals;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static final float[] PRESS = new float[7];
    private static boolean leftWas, rightWas;
    private static long flashUntil, lastFrame;
    private static float step;
    /** Tryb screenshota (F8): ukrywa caly HUD moda. */
    static boolean hidden;

    static void flash() {
        flashUntil = System.currentTimeMillis() + 200;
    }

    static void tick() {
        long limit = System.currentTimeMillis() - 1000;
        while (!LEFT.isEmpty() && LEFT.peek() < limit) LEFT.poll();
        while (!RIGHT.isEmpty() && RIGHT.peek() < limit) RIGHT.poll();
    }

    static int leftCps() {
        return LEFT.size();
    }

    static int rightCps() {
        return RIGHT.size();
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
        if (mc.player == null || mc.level == null) return;
        long now = System.currentTimeMillis();
        step = Math.min(1f, (now - lastFrame) / 90f * Config.get("animSpeed") / 100f);
        lastFrame = now;
        sample(now);
        if (mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;
        if (hidden) {
            Guard.run("photo", () -> Fx.photo(g, mc, now));
            return;
        }
        Guard.run("fx.under", () -> Fx.under(g, mc, now));

        if (Config.Option.HITCOLOR.on && now < flashUntil) {
            int alpha = (int) (70 * (flashUntil - now) / 200);
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), Draw.argb(alpha, Config.COLORS[Config.hitColor]));
        }
        Elements.render(g, mc, false);
        Guard.run("extras", () -> Extras.render(g, mc, now));
        Guard.run("overlay", () -> Overlay.render(g, mc, now));
        Guard.run("fancy", () -> Fancy.render(g, mc, now));
        Guard.run("anim.hud", () -> AnimFx.hud(g, mc, now));
        Guard.run("item.hud", () -> ItemFx.hud(g, mc, now));
        if (Config.Option.CROSSHAIR.on && mc.options.getCameraType().isFirstPerson()) {
            Guard.run("crosshair", () -> crosshair(g));
        }
        Guard.run("fx.over", () -> Fx.over(g, mc, now));
    }

    static void keystrokes(GuiGraphics g, Minecraft mc, Elements.Element e) {
        key(g, e, 0, "W", 22, 0, 20, mc.options.keyUp.isDown());
        key(g, e, 1, "A", 0, 22, 20, mc.options.keyLeft.isDown());
        key(g, e, 2, "S", 22, 22, 20, mc.options.keyDown.isDown());
        key(g, e, 3, "D", 44, 22, 20, mc.options.keyRight.isDown());
        key(g, e, 4, "LPM " + LEFT.size(), 0, 44, 31, leftWas && mc.screen == null);
        key(g, e, 5, "PPM " + RIGHT.size(), 33, 44, 31, rightWas && mc.screen == null);
        key(g, e, 6, "SPACJA", 0, 66, 64, mc.options.keyJump.isDown());
    }

    private static void key(GuiGraphics g, Elements.Element e, int id, String text, int x, int y, int w,
                            boolean down) {
        PRESS[id] += ((down ? 1f : 0f) - PRESS[id]) * step;
        float t = PRESS[id];
        int color = Draw.mix(Config.get("background"), Draw.accent(x / 64f), t);
        int in = Math.round(t);
        Draw.round(g, x + in, y + in, w - in * 2, 20 - in * 2, Config.get("radius") / 2,
                Draw.argb((int) (e.alpha * 255 / 100 + 60 * t), color));
        Draw.text(g, text, x + (w - Draw.width(text)) / 2, y + 6, Draw.argb(255, e.textColor()));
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
}
