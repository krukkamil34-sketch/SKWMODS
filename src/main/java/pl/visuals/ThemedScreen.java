package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/**
 * Baza ekranow moda. Klikniecia sprawdzane w render(), bo sygnatura mouseClicked
 * rozni sie miedzy wersjami 1.21.x.
 */
abstract class ThemedScreen extends Screen {
    private boolean leftWas = true, rightWas = true;
    boolean click, rightClick, mouseDown;
    int mx, my;

    ThemedScreen() {
        super(Component.literal("SKW MODS"));
    }

    void input(int mouseX, int mouseY) {
        long window = GLFW.glfwGetCurrentContext();
        boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        click = left && !leftWas;
        rightClick = right && !rightWas;
        leftWas = left;
        rightWas = right;
        mouseDown = left;
        mx = mouseX;
        my = mouseY;
    }

    boolean hovered(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Zwraca 1 dla lewego, -1 dla prawego przycisku, 0 gdy nie kliknieto. */
    int pressed(int x, int y, int w, int h) {
        if (!(click || rightClick) || !hovered(x, y, w, h)) return 0;
        int direction = click ? 1 : -1;
        click = false;
        rightClick = false;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        return direction;
    }

    int button(GuiGraphics g, String text, int x, int y, int w, int color) {
        boolean over = hovered(x, y, w, 18);
        Draw.round(g, x, y, w, 18, Config.get("radius") / 2, Draw.argb(255,
                over ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.35f) : Config.get("button")));
        float scale = Config.get("textScale") / 100f;
        int textWidth = Math.min(w - 6, Math.round(Draw.width(text) * scale));
        Draw.label(g, text, x + (w - textWidth) / 2, y + 5, w - 6, Draw.argb(255, color));
        return pressed(x, y, w, 18);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
