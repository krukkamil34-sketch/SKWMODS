package pl.visuals;

import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Wlasne klawisze do wlaczania i wylaczania funkcji (ustawiane w menu: funkcja, "Klawisz"). */
final class Binds {
    private static final boolean[] WAS = new boolean[Config.Option.values().length];
    private static final Map<Integer, String> NAMES = Map.ofEntries(
            Map.entry(GLFW.GLFW_KEY_SPACE, "Spacja"), Map.entry(GLFW.GLFW_KEY_TAB, "Tab"),
            Map.entry(GLFW.GLFW_KEY_ENTER, "Enter"), Map.entry(GLFW.GLFW_KEY_BACKSPACE, "Backspace"),
            Map.entry(GLFW.GLFW_KEY_INSERT, "Insert"), Map.entry(GLFW.GLFW_KEY_DELETE, "Delete"),
            Map.entry(GLFW.GLFW_KEY_HOME, "Home"), Map.entry(GLFW.GLFW_KEY_END, "End"),
            Map.entry(GLFW.GLFW_KEY_PAGE_UP, "Page Up"), Map.entry(GLFW.GLFW_KEY_PAGE_DOWN, "Page Down"),
            Map.entry(GLFW.GLFW_KEY_UP, "Strzałka w górę"), Map.entry(GLFW.GLFW_KEY_DOWN, "Strzałka w dół"),
            Map.entry(GLFW.GLFW_KEY_LEFT, "Strzałka w lewo"), Map.entry(GLFW.GLFW_KEY_RIGHT, "Strzałka w prawo"),
            Map.entry(GLFW.GLFW_KEY_LEFT_SHIFT, "Lewy Shift"), Map.entry(GLFW.GLFW_KEY_RIGHT_SHIFT, "Prawy Shift"),
            Map.entry(GLFW.GLFW_KEY_LEFT_CONTROL, "Lewy Ctrl"), Map.entry(GLFW.GLFW_KEY_RIGHT_CONTROL, "Prawy Ctrl"),
            Map.entry(GLFW.GLFW_KEY_LEFT_ALT, "Lewy Alt"), Map.entry(GLFW.GLFW_KEY_RIGHT_ALT, "Prawy Alt"),
            Map.entry(GLFW.GLFW_KEY_CAPS_LOCK, "Caps Lock"), Map.entry(GLFW.GLFW_KEY_GRAVE_ACCENT, "`"));

    private Binds() {}

    static String name(int key) {
        if (key <= 0) return "Brak";
        String special = NAMES.get(key);
        if (special != null) return special;
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) return String.valueOf((char) key);
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) return String.valueOf((char) key);
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        if (key >= GLFW.GLFW_KEY_KP_0 && key <= GLFW.GLFW_KEY_KP_9) return "Num " + (key - GLFW.GLFW_KEY_KP_0);
        return "Klawisz " + key;
    }

    /** Sprawdza klawisze funkcji; reaguje na nacisniecie tylko w grze (bez otwartego ekranu). */
    static void tick(Minecraft mc) {
        for (Config.Option o : Config.Option.values()) {
            int key = Config.get("k." + o.name());
            if (key <= 0) {
                WAS[o.ordinal()] = false;
                continue;
            }
            boolean down = VisualsMod.isKeyDown(key);
            if (down && !WAS[o.ordinal()] && mc.screen == null && mc.player != null) {
                o.on = !o.on;
                Config.save();
                mc.player.displayClientMessage(Component.literal("SKW MODS: " + o.label + (o.on ? " włączone"
                        : " wyłączone")), true);
            }
            WAS[o.ordinal()] = down;
        }
    }
}
