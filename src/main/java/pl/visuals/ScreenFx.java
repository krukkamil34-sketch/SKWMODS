package pl.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

/** Dotyczy wszystkich ekranow gry, takze ustawien: animacja otwarcia i wlasny kursor. */
final class ScreenFx {
    private static Screen last;
    private static long opened;
    private static boolean hidden;

    /** Milisekundy od otwarcia ekranu. */
    static long age() {
        return System.currentTimeMillis() - opened;
    }

    // Fabric zeruje eventy ekranu przy kazdym init i zmianie rozmiaru okna, wiec rejestrujemy je za kazdym razem;
    // czas otwarcia zmienia sie tylko przy nowym ekranie
    static void hook(Screen screen) {
        if (screen != last) {
            last = screen;
            opened = System.currentTimeMillis();
        }
        long start = opened;
        ScreenEvents.beforeRender(screen).register((s, g, mx, my, delta) -> AnimFx.begin(s, g, start));
        ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> AnimFx.end(g));
        ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> after(s, g, mx, my));
    }

    private static void after(Screen screen, GuiGraphics g, int mx, int my) {
        if (Config.Option.SCREENANIM.on && !(screen instanceof ThemedScreen)) {
            float duration = 240f * 100f / Config.get("animSpeed");
            float t = (System.currentTimeMillis() - opened) / duration;
            if (t < 1f) g.fill(0, 0, g.guiWidth(), g.guiHeight(), Draw.argb((int) (120 * (1 - t) * (1 - t)), 0));
        }
        if (Config.Option.BTNANIM.on && !(screen instanceof ThemedScreen)) AnimFx.buttons(g, screen, mx, my);
        long window = GLFW.glfwGetCurrentContext();
        if (Config.Option.CURSOR.on) {
            GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
            hidden = true;
            CursorArt.draw(g, mx, my);
        } else if (hidden) {
            GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
            hidden = false;
        }
    }
}
