package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/**
 * Wlasny panel bez widgetow Minecrafta. Klikniecia sa sprawdzane w render(),
 * bo sygnatura mouseClicked rozni sie miedzy wersjami 1.21.x.
 */
public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Walka", "Efekty", "Cząstki", "HUD 2", "Animacje", "Świat", "Styl"};
    private static final Config.Option[][] PAGES = {
            {KEYS, ARMOR, POTION, FPS, COORDS, COMPASS, CLOCK, BIOME, PING, WEATHER, WORLDTIME, ARROWS,
                    TOTEMS, DURABILITY},
            {COMBO, HITCOLOR, DAMAGE, TARGET, HIT, KILL, TOTEMANIM, SPRINT},
            {ZOOM, FULLBRIGHT, LOWFIRE, WATER, TRAIL, HAT, SCREENSHOT, CROSSHAIR},
            {BODYGLOW, WATERFX, HEARTS, JUMPFX, LANDFX, SPRINTFX, HURTFX, BREAKFX, CRITFX, TPFX, XPFX, RAINFX},
            {HEALTHBAR, SLOTFX, DMGNUM, WATERMARK, NOTIFY},
            {HANDSWAY, SWORDANIM, EATANIM, CROUCHANIM, ELYTRAFX, OUTLINE, CAMERA},
            {LEAVES, CRYSTALFX, PORTALFX, CHESTLINE, CHESTFX, ENCHGLOW, XPBAR, ADVFX, PAUSEANIM, TITLEANIM},
    };

    private static final int PANEL = 0xF0141420, SIDE = 0xFF1C1C2B, CARD = 0xFF242436, HOVER = 0xFF303048;
    private static final int ACCENT = 0xFF8B5CF6, GREEN = 0xFF34D399, RED = 0xFF7F3B4A, GREY = 0xFF9A9AB0;
    private static final int WHITE = 0xFFFFFFFF;

    private static int tab;

    private final Map<Config.Option, Float> knobs = new HashMap<>();
    private boolean mouseWasDown = true;
    private boolean click;
    private int mx, my;

    public MenuScreen() {
        super(Component.literal("SKW MODS"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // W 1.21.4-1.21.5 to super.render rysuje tlo
        super.render(g, mouseX, mouseY, delta);
        boolean down = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(),
                GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        click = down && !mouseWasDown;
        mouseWasDown = down;
        mx = mouseX;
        my = mouseY;

        int w = Math.min(380, width - 10), h = 222;
        int x = (width - w) / 2, y = (height - h) / 2;

        box(g, x - 1, y - 1, w + 2, h + 2, ACCENT);
        box(g, x, y, w, h, PANEL);
        g.fill(x, y + 1, x + 64, y + h - 1, SIDE);
        g.drawString(font, "§lSKW MODS", x + 6, y + 9, ACCENT);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 30 + i * 22;
            boolean active = i == tab;
            if (active || hovered(x + 4, ty, 56, 18)) box(g, x + 4, ty, 56, 18, active ? ACCENT : HOVER);
            g.drawString(font, TABS[i], x + 10, ty + 5, active ? WHITE : GREY, false);
            if (pressed(x + 4, ty, 56, 18)) tab = i;
        }

        int cx = x + 70, cardW = (w - 70 - 10) / 2;
        g.drawString(font, TABS[tab], cx, y + 9, WHITE);
        g.fill(cx, y + 21, x + w - 6, y + 22, 0x40FFFFFF);

        if (tab < PAGES.length) {
            for (int i = 0; i < PAGES[tab].length; i++) {
                toggle(g, PAGES[tab][i], cx + (i % 2) * (cardW + 4), y + 27 + (i / 2) * 23, cardW);
            }
        } else {
            styles(g, cx, y + 27, w - 76);
        }

        int by = y + h - 22, bw = (w - 76 - 8) / 3;
        if (button(g, "Włącz wszystko", cx, by, bw, GREEN)) setAll(true);
        if (button(g, "Wyłącz wszystko", cx + bw + 4, by, bw, 0xFFF87171)) setAll(false);
        if (button(g, "Zamknij", cx + (bw + 4) * 2, by, bw, WHITE)) onClose();
    }

    private void toggle(GuiGraphics g, Config.Option o, int x, int y, int w) {
        box(g, x, y, w, 20, hovered(x, y, w, 20) ? HOVER : CARD);
        g.drawString(font, font.plainSubstrByWidth(o.label, w - 30), x + 5, y + 6, o.on ? WHITE : GREY, false);

        float target = o.on ? 1f : 0f;
        float t = knobs.getOrDefault(o, target);
        t += (target - t) * 0.25f;
        knobs.put(o, t);

        int sx = x + w - 23;
        box(g, sx, y + 5, 18, 10, o.on ? GREEN : RED);
        int knob = sx + 1 + Math.round(t * 8);
        box(g, knob, y + 6, 8, 8, WHITE);

        if (pressed(x, y, w, 20)) {
            o.on = !o.on;
            Config.save();
        }
    }

    private void styles(GuiGraphics g, int x, int y, int w) {
        if (cycle(g, "Kolor trafienia", Config.COLOR_NAMES[Config.hitColor], Config.COLORS[Config.hitColor], x, y, w)) {
            Config.hitColor = (Config.hitColor + 1) % Config.COLORS.length;
            Config.save();
        }
        if (cycle(g, "Kształt celownika", Config.CROSSHAIR_NAMES[Config.crosshairStyle], -1, x, y + 24, w)) {
            Config.crosshairStyle = (Config.crosshairStyle + 1) % Config.CROSSHAIR_NAMES.length;
            Config.save();
        }
        if (cycle(g, "Kolor celownika", Config.COLOR_NAMES[Config.crosshairColor],
                Config.COLORS[Config.crosshairColor], x, y + 48, w)) {
            Config.crosshairColor = (Config.crosshairColor + 1) % Config.COLORS.length;
            Config.save();
        }
        if (cycle(g, "Koordynaty", Config.COORD_NAMES[Config.coordStyle], -1, x, y + 72, w)) {
            Config.coordStyle = (Config.coordStyle + 1) % Config.COORD_NAMES.length;
            Config.save();
        }
    }

    private boolean cycle(GuiGraphics g, String name, String value, int rgb, int x, int y, int w) {
        box(g, x, y, w, 20, hovered(x, y, w, 20) ? HOVER : CARD);
        g.drawString(font, name, x + 6, y + 6, WHITE, false);
        int vx = x + w - 6 - font.width(value);
        g.drawString(font, value, vx, y + 6, ACCENT, false);
        if (rgb != -1) box(g, vx - 14, y + 5, 10, 10, 0xFF000000 | rgb);
        return pressed(x, y, w, 20);
    }

    private boolean button(GuiGraphics g, String text, int x, int y, int w, int color) {
        box(g, x, y, w, 16, hovered(x, y, w, 16) ? HOVER : CARD);
        String shown = font.plainSubstrByWidth(text, w - 4);
        g.drawString(font, shown, x + (w - font.width(shown)) / 2, y + 4, color, false);
        return pressed(x, y, w, 16);
    }

    // Prostokat ze scietymi rogami
    private static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x, y + 1, x + w, y + h - 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
    }

    private boolean hovered(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean pressed(int x, int y, int w, int h) {
        if (!click || !hovered(x, y, w, h)) return false;
        click = false;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        return true;
    }

    private void setAll(boolean on) {
        for (Config.Option o : Config.Option.values()) o.on = on;
        Config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
