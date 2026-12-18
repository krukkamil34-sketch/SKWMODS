package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends ThemedScreen {
    // Kolejnosc jak Config.CATEGORIES
    private static final Config.Option[][] MODULES = {
            {HITCOLOR, HIT, KILL, DAMAGE, FULLBRIGHT, LOWFIRE, WATER, ZOOM, CROSSHAIR, TRAIL, HAT, BODYGLOW,
                    OUTLINE, WATERFX, HEARTS, JUMPFX, LANDFX, SPRINTFX, HURTFX, BREAKFX, CRITFX, TPFX, XPFX,
                    RAINFX, LEAVES, CRYSTALFX, PORTALFX, CHESTLINE, CHESTFX, ELYTRAFX, ENCHGLOW, ORBIT, SOULFX,
                    FOOTSTEP, STARTRAIL, HEARTAURA, ELECTRIC, FIREFLIES, GALAXY, TRAILAURA, ITEMGLOW, BREAKOVERLAY},
            {FPS, CPS, RAM, COORDS, KEYS, ARMOR, POTION, TARGET, COMBO, COMPASS, CLOCK, BIOME, PING, WORLDTIME,
                    WEATHER, ARROWS, TOTEMS, HEALTHBAR, SPRINT, WATERMARK, DURABILITY, DMGNUM, SESSION, WORLDINFO,
                    DIRARROW, INVPREVIEW, COOLDOWN},
            {},
            {HANDSWAY, SWORDANIM, EATANIM, CROUCHANIM, CAMERA, FREELOOK, LANDCAM, TOTEMANIM, SCREENSHOT, SLOTFX, XPBAR, ADVFX},
            {CURSOR, SCREENANIM, TITLEBG, PAUSEANIM, TITLEANIM, INVDECO, NOTIFY, BLUR, FONT},
            {},
    };

    private record Row(String label, Config.Option option, Supplier<String> value, int swatch, IntConsumer action) {}

    private static final String[] PMODES = {"Kolor motywu", "Tęcza", "Losowe", "Zależne od czasu"};
    private static int presetIndex;
    private static int category;
    private static Config.Option details;

    private final Map<Config.Option, Float> knobs = new HashMap<>();
    private final Map<Integer, Float> hover = new HashMap<>();
    private final StringBuilder search = new StringBuilder();
    private final boolean[] keys = new boolean[GLFW.GLFW_KEY_LAST + 1];
    private float open;
    private boolean closing;
    private long last = System.currentTimeMillis(), toastUntil, backspaceAt;
    private String toast = "";
    private int scroll, maxScroll;

    public MenuScreen() {
        details = null;
    }

    /** Uzywane przez edytor HUD i test w CI. */
    void show(int newCategory, Config.Option module) {
        category = newCategory;
        details = module;
        scroll = 0;
    }

    private void toast(String text) {
        toast = text;
        toastUntil = System.currentTimeMillis() + 2000;
    }

    @Override
    protected void init() {
        // Klawisze wcisniete przy otwarciu nie trafiaja do wyszukiwarki
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_Z; key++) keys[key] = down(key);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (Config.Option.BLUR.on) super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(0, 0, width, height, Draw.argb((int) (150 * open), 0));
    }

    @Override
    public void onClose() {
        Config.save();
        closing = true;
    }

    @Override
    public void removed() {
        Config.save();
        cursor(true);
    }

    private void cursor(boolean visible) {
        GLFW.glfwSetInputMode(GLFW.glfwGetCurrentContext(), GLFW.GLFW_CURSOR,
                visible ? GLFW.GLFW_CURSOR_NORMAL : GLFW.GLFW_CURSOR_HIDDEN);
    }

    private static boolean down(int key) {
        return VisualsMod.isKeyDown(key);
    }

    // Wlasna obsluga klawiatury: charTyped ma inne sygnatury w roznych wersjach
    private void typing(long now) {
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_Z; key++) {
            boolean pressed = down(key);
            boolean fresh = pressed && !keys[key];
            keys[key] = pressed;
            boolean allowed = key == GLFW.GLFW_KEY_SPACE || key >= GLFW.GLFW_KEY_A
                    || (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9);
            if (fresh && allowed && search.length() < 24) {
                search.append(Character.toLowerCase((char) key));
                details = null;
                scroll = 0;
            }
        }
        if (down(GLFW.GLFW_KEY_BACKSPACE) && search.length() > 0 && now > backspaceAt) {
            search.setLength(search.length() - 1);
            backspaceAt = now + 130;
            scroll = 0;
        }
        if (!down(GLFW.GLFW_KEY_BACKSPACE)) backspaceAt = 0;
    }

    private static String plain(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('ł', 'l');
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // W 1.21.4-1.21.5 to super.render rysuje tlo
        super.render(g, mouseX, mouseY, delta);
        long now = System.currentTimeMillis();
        float dt = Math.min(100, now - last);
        last = now;
        float speed = Config.get("animSpeed") / 100f;
        open = Math.max(0, Math.min(1, open + (closing ? -dt : dt) / 180f * speed));
        if (closing && open <= 0) {
            minecraft.setScreen(null);
            return;
        }
        if (!closing) typing(now);

        int w = 400, h = 232;
        float scale = Math.min(Config.get("guiScale") / 100f, Math.min((width - 8f) / w, (height - 8f) / h));
        float eased = 1 - (1 - open) * (1 - open) * (1 - open);
        float shown = scale * (0.85f + 0.15f * eased);
        float left = (width - w * shown) / 2, top = (height - h * shown) / 2;
        input((int) ((mouseX - left) / shown), (int) ((mouseY - top) / shown));
        if (closing) click = rightClick = false;

        Gfx.push(g, left, top, shown);
        panel(g, w, h);
        Gfx.pop(g);

        if (now < toastUntil) {
            int tw = Draw.width(toast) + 20;
            Draw.round(g, (width - tw) / 2, height - 30, tw, 20, Config.get("radius"),
                    Draw.argb(235, Config.get("button")));
            Draw.text(g, toast, (width - tw) / 2 + 10, height - 24, Draw.argb(255, Config.get("text")));
        }
    }

    private void panel(GuiGraphics g, int w, int h) {
        int radius = Config.get("radius"), alpha = Config.get("opacity") * 255 / 100;
        int text = Draw.argb(255, Config.get("text"));
        int grey = Draw.argb(255, Draw.mix(Config.get("text"), Config.get("background"), 0.4f));

        Draw.round(g, -1, -1, w + 2, h + 2, radius + 1, Draw.argb(alpha, Draw.accent(0.5f)));
        Draw.round(g, 0, 0, w, h, radius, Draw.argb(alpha, Config.get("background")));
        Draw.gradient(g, radius, 0, w - radius * 2, 2, 255);
        Draw.text(g, "SKW MODS", 12, 10, Draw.argb(255, Draw.accent(0)));

        for (int slot = 0; slot < Config.CATEGORIES.length; slot++) {
            int id = Config.get("cat" + slot), y = 30 + slot * 24;
            boolean active = id == category && search.length() == 0;
            float t = hover.getOrDefault(slot, 0f);
            t += ((hovered(8, y, 80, 20) ? 1f : 0f) - t) * 0.25f;
            hover.put(slot, t);
            if (active) Draw.round(g, 8, y, 80, 20, radius / 2 + 2, Draw.argb(255, Draw.accent(slot / 6f)));
            else if (t > 0.02f) Draw.round(g, 8, y, 80, 20, radius / 2 + 2, Draw.argb((int) (t * 200), Config.get("button")));
            Draw.label(g, Config.CATEGORIES[id], 15 + Math.round(t * 3), y + 6, 70, active ? text : grey);
            if (pressed(8, y, 80, 20) != 0) {
                category = id;
                details = null;
                search.setLength(0);
                scroll = 0;
            }
        }
        if (button(g, "Zamknij", 8, h - 24, 80, Config.get("text")) != 0) onClose();

        int x = 96, cw = w - x - 8;
        Draw.round(g, x, 6, cw, 18, radius / 2, Draw.argb(255, Config.get("button")));
        boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
        Draw.label(g, search.length() == 0 ? "Szukaj funkcji... (zacznij pisać)" : search + (blink ? "_" : ""),
                x + 7, 11, cw - 14, search.length() == 0 ? grey : text);

        if (details != null && search.length() == 0) {
            module(g, x, cw, text);
        } else if (search.length() > 0) {
            List<Config.Option> found = new ArrayList<>();
            String query = plain(search.toString());
            for (Config.Option o : Config.Option.values()) if (plain(o.label).contains(query)) found.add(o);
            cards(g, found, x, 30, cw, 8, text, grey);
        } else if (MODULES[category].length == 0) {
            rows(g, category == 2 ? colorRows() : settingRows(), x, 30, cw, 16, text);
        } else if (category == 1) {
            if (button(g, "Otwórz HUD Editor", x, 30, cw, Draw.accent(0.5f)) != 0) {
                minecraft.setScreen(new HudEditorScreen(this));
            }
            cards(g, List.of(MODULES[1]), x, 52, cw, 7, text, grey);
        } else {
            cards(g, List.of(MODULES[category]), x, 30, cw, 8, text, grey);
        }
    }

    // Dwie kolumny; przewijanie po calych wierszach, wiec bez przycinania
    private void cards(GuiGraphics g, List<Config.Option> list, int x, int y, int w, int visible, int text, int grey) {
        maxScroll = Math.max(0, (list.size() + 1) / 2 - visible);
        scroll = Math.min(scroll, maxScroll);
        int cardW = (w - 10) / 2, radius = Config.get("radius") / 2 + 1;
        for (int i = scroll * 2; i < Math.min(list.size(), (scroll + visible) * 2); i++) {
            Config.Option o = list.get(i);
            int cx = x + (i % 2) * (cardW + 4), cy = y + ((i / 2) - scroll) * 24;
            boolean over = hovered(cx, cy, cardW, 21);
            Draw.round(g, cx, cy, cardW, 21, radius, Draw.argb(255,
                    over ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.25f) : Config.get("button")));
            Draw.label(g, o.label, cx + 7, cy + 7, cardW - 36, o.on ? text : grey);
            toggle(g, o, cx + cardW - 25, cy + 5);
            if (pressed(cx + cardW - 29, cy, 29, 21) != 0) {
                o.on = !o.on;
                Config.save();
                toast(o.label + (o.on ? ": włączone" : ": wyłączone"));
            } else if (pressed(cx, cy, cardW - 29, 21) != 0) {
                details = o;
                search.setLength(0);
                scroll = 0;
            }
        }
        scrollbar(g, x + w - 3, y, visible * 24 - 3, visible);
        Draw.label(g, "Kliknij nazwę, aby otworzyć ustawienia", x, 224, w, grey);
    }

    private void scrollbar(GuiGraphics g, int x, int y, int h, int visible) {
        if (maxScroll <= 0) return;
        int size = Math.max(12, h * visible / (visible + maxScroll));
        Draw.round(g, x, y + (h - size) * scroll / maxScroll, 3, size, 1, Draw.argb(255, Draw.accent(0.5f)));
    }

    private void toggle(GuiGraphics g, Config.Option o, int x, int y) {
        float target = o.on ? 1f : 0f;
        float t = knobs.getOrDefault(o, target);
        t += (target - t) * Math.min(1f, 0.25f * Config.get("animSpeed") / 100f);
        knobs.put(o, t);
        Draw.round(g, x, y, 20, 11, 5, Draw.argb(255, Draw.mix(0x55556A, Config.get("highlight"), t)));
        Draw.round(g, x + 1 + Math.round(t * 9), y + 1, 9, 9, 4, 0xFFFFFFFF);
    }

    private void rows(GuiGraphics g, List<Row> rows, int x, int y, int w, int visibleHalf, int text) {
        int visible = visibleHalf / 2;
        maxScroll = Math.max(0, rows.size() - visible);
        scroll = Math.min(scroll, maxScroll);
        for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++) {
            Row row = rows.get(i);
            int ry = y + (i - scroll) * 23;
            Draw.round(g, x, ry, w - 6, 20, Config.get("radius") / 2 + 1, Draw.argb(255, hovered(x, ry, w - 6, 20)
                    ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.25f) : Config.get("button")));
            Draw.label(g, row.label(), x + 7, ry + 6, w / 2, text);
            if (row.option() != null) {
                toggle(g, row.option(), x + w - 32, ry + 5);
            } else if (row.value() != null) {
                String value = row.value().get();
                int vx = x + w - 14 - Math.min(w / 2 - 30,
                        Math.round(Draw.width(value) * Config.get("textScale") / 100f));
                Draw.label(g, value, vx, ry + 6, w / 2 - 30, Draw.argb(255, Draw.accent(0.6f)));
                if (row.swatch() >= 0) Draw.round(g, vx - 15, ry + 5, 10, 10, 3, Draw.argb(255, row.swatch()));
            }
            int direction = pressed(x, ry, w - 6, 20);
            if (direction != 0) {
                row.action().accept(direction);
                Config.save();
            }
        }
        scrollbar(g, x + w - 3, y, visible * 23 - 3, visible);
        Draw.label(g, "Lewy klik: dalej · prawy klik: wstecz · kółko: przewijanie", x, 224, w, text);
    }

    private static Row value(String label, Supplier<String> value, int swatch, IntConsumer action) {
        return new Row(label, null, value, swatch, action);
    }

    private static int cycle(int now, int direction, int size) {
        return Math.floorMod(now + direction, size);
    }

    private static int step(int now, int direction, int by, int min, int max) {
        int next = now + direction * by;
        return next > max ? min : next < min ? max : next;
    }

    private static Row number(String label, String key, int by, int min, int max, String unit) {
        return value(label, () -> Config.get(key) + unit, -1,
                d -> Config.set(key, step(Config.get(key), d, by, min, max)));
    }

    private static Row color(String label, String key) {
        int[] palette = {0x8B5CF6, 0xD946EF, 0xEC4899, 0xEF4444, 0xF97316, 0xFACC15, 0x22C55E, 0x34D399, 0x22D3EE,
                0x0EA5E9, 0x3B82F6, 0xFFFFFF, 0x9CA3AF, 0x242436, 0x141420, 0x000000};
        return value(label, () -> String.format("#%06X", Config.get(key)), Config.get(key), d -> {
            int now = -1;
            for (int i = 0; i < palette.length; i++) if (palette[i] == Config.get(key)) now = i;
            Config.set(key, palette[now < 0 ? 0 : cycle(now, d, palette.length)]);
        });
    }

    private List<Row> colorRows() {
        List<Row> rows = new ArrayList<>();
        rows.add(value("Motyw", () -> Config.THEMES[Config.get("theme")], Config.get("main"), d -> {
            Config.theme(cycle(Config.get("theme"), d, Config.THEMES.length));
            toast("Motyw: " + Config.THEMES[Config.get("theme")]);
        }));
        rows.add(value("Tryb kolorów", () -> Config.MODE_NAMES[Config.get("mode")], -1,
                d -> Config.set("mode", cycle(Config.get("mode"), d, Config.MODE_NAMES.length))));
        rows.add(value("Kolory cząsteczek", () -> PMODES[Config.get("pmode")], -1,
                d -> Config.set("pmode", cycle(Config.get("pmode"), d, PMODES.length))));
        rows.add(color("Kolor główny", "main"));
        rows.add(color("Drugi kolor gradientu", "second"));
        rows.add(color("Kolor tła", "background"));
        rows.add(color("Kolor przycisków", "button"));
        rows.add(color("Kolor zaznaczenia", "highlight"));
        rows.add(color("Kolor tekstu", "text"));
        rows.add(value("Kolor trafienia", () -> Config.COLOR_NAMES[Config.hitColor], Config.COLORS[Config.hitColor],
                d -> Config.hitColor = cycle(Config.hitColor, d, Config.COLORS.length)));
        rows.add(value("Kolor celownika", () -> Config.COLOR_NAMES[Config.crosshairColor],
                Config.COLORS[Config.crosshairColor],
                d -> Config.crosshairColor = cycle(Config.crosshairColor, d, Config.COLORS.length)));
        return rows;
    }

    private List<Row> settingRows() {
        List<Row> rows = new ArrayList<>();
        rows.add(value("Preset efektów", () -> Config.PRESET_NAMES[presetIndex], -1, d -> {
            presetIndex = cycle(presetIndex, d, Config.PRESET_NAMES.length);
            Config.preset(presetIndex);
            toast("Preset: " + Config.PRESET_NAMES[presetIndex]);
        }));
        rows.add(number("Gęstość cząsteczek", "density", 10, 10, 300, "%"));
        rows.add(number("Rozmiar GUI", "guiScale", 10, 60, 150, "%"));
        rows.add(number("Wielkość tekstu", "textScale", 10, 70, 120, "%"));
        rows.add(number("Przezroczystość menu", "opacity", 10, 30, 100, "%"));
        rows.add(number("Zaokrąglenie rogów", "radius", 2, 0, 12, " px"));
        rows.add(number("Szybkość animacji", "animSpeed", 25, 25, 300, "%"));
        rows.add(number("Profil", "profile", 1, 1, 3, ""));
        rows.add(value("Zapisz profil", () -> ">", -1, d -> toast(Config.saveProfile()
                ? "Zapisano profil " + Config.get("profile") : "Nie udało się zapisać")));
        rows.add(value("Wczytaj profil", () -> ">", -1, d -> toast(Config.loadProfile()
                ? "Wczytano profil " + Config.get("profile") : "Ten profil jest pusty")));
        rows.add(value("Eksport do schowka", () -> ">", -1, d -> {
            minecraft.keyboardHandler.setClipboard(Config.export());
            toast("Skopiowano konfigurację");
        }));
        rows.add(value("Import ze schowka", () -> ">", -1, d -> toast(
                Config.importFrom(minecraft.keyboardHandler.getClipboard())
                        ? "Wczytano konfigurację" : "W schowku nie ma konfiguracji SKW")));
        rows.add(value("Reset ustawień", () -> ">", -1, d -> {
            Config.reset();
            toast("Przywrócono domyślne");
        }));
        for (int slot = 0; slot < Config.CATEGORIES.length; slot++) {
            int at = slot;
            rows.add(value("Pozycja " + (slot + 1) + " w menu", () -> Config.CATEGORIES[Config.get("cat" + at)], -1,
                    d -> move(at, cycle(at, d, Config.CATEGORIES.length))));
        }
        return rows;
    }

    // Zamiana miejscami, zeby kazda kategoria wystepowala raz
    private static void move(int from, int to) {
        int a = Config.get("cat" + from), b = Config.get("cat" + to);
        Config.set("cat" + from, b);
        Config.set("cat" + to, a);
    }

    private void module(GuiGraphics g, int x, int w, int text) {
        Config.Option o = details;
        if (button(g, "< Wróć", x, 30, 60, Config.get("text")) != 0) {
            details = null;
            scroll = 0;
            return;
        }
        Draw.label(g, o.label, x + 68, 35, w - 70, Draw.argb(255, Draw.accent(0.4f)));

        List<Row> rows = new ArrayList<>();
        rows.add(new Row("Włączone", o, null, -1, d -> o.on = !o.on));
        Elements.Element e = Elements.byOption(o);
        if (e != null) {
            rows.add(value("Kolor", () -> Elements.PALETTE_NAMES[e.color],
                    e.color == 0 ? -1 : Elements.PALETTE[e.color],
                    d -> e.color = cycle(e.color, d, Elements.PALETTE.length)));
            rows.add(value("Rozmiar", () -> e.scale + "%", -1, d -> e.scale = step(e.scale, d, 10, 50, 300)));
            rows.add(value("Tło", () -> e.alpha + "%", -1, d -> e.alpha = step(e.alpha, d, 10, 0, 100)));
            rows.add(number("Odstępy HUD", "spacing", 1, 0, 10, " px"));
            rows.add(value("Domyślna pozycja", () -> ">", -1, d -> {
                e.reset();
                toast("Przywrócono " + o.label);
            }));
        }
        if (Config.PARTICLE_OPTIONS.contains(o)) {
            rows.add(number("Gęstość cząsteczek", "density", 10, 10, 300, "%"));
            rows.add(value("Kolory cząsteczek", () -> PMODES[Config.get("pmode")], -1,
                    d -> Config.set("pmode", cycle(Config.get("pmode"), d, PMODES.length))));
        }
        if (o == CURSOR) {
            rows.add(value("Kształt", () -> CursorArt.SHAPES[Config.get("cshape")], -1,
                    d -> Config.set("cshape", cycle(Config.get("cshape"), d, CursorArt.SHAPES.length))));
            rows.add(value("Kolor", () -> CursorArt.COLOR_NAMES[Config.get("ccolor")], -1,
                    d -> Config.set("ccolor", cycle(Config.get("ccolor"), d, CursorArt.COLOR_NAMES.length))));
            rows.add(number("Rozmiar", "csize", 10, 50, 300, "%"));
            rows.add(value("Czarny obrys", () -> Config.get("coutline") == 1 ? "Tak" : "Nie", -1,
                    d -> Config.set("coutline", 1 - Config.get("coutline"))));
        }
        if (o == FREELOOK) {
            rows.add(value("Klawisz (trzymaj)", () -> FreeLook.KEY_NAMES[Config.get("flkey")], -1,
                    d -> Config.set("flkey", cycle(Config.get("flkey"), d, FreeLook.KEY_NAMES.length))));
        }
        if (o == COORDS) {
            rows.add(value("Format", () -> Config.COORD_NAMES[Config.coordStyle], -1,
                    d -> Config.coordStyle = cycle(Config.coordStyle, d, Config.COORD_NAMES.length)));
        }
        if (o == CROSSHAIR) {
            rows.add(value("Kształt", () -> Config.CROSSHAIR_NAMES[Config.crosshairStyle], -1,
                    d -> Config.crosshairStyle = cycle(Config.crosshairStyle, d, Config.CROSSHAIR_NAMES.length)));
            rows.add(value("Kolor", () -> Config.COLOR_NAMES[Config.crosshairColor],
                    Config.COLORS[Config.crosshairColor],
                    d -> Config.crosshairColor = cycle(Config.crosshairColor, d, Config.COLORS.length)));
        }
        if (o == HITCOLOR) {
            rows.add(value("Kolor", () -> Config.COLOR_NAMES[Config.hitColor], Config.COLORS[Config.hitColor],
                    d -> Config.hitColor = cycle(Config.hitColor, d, Config.COLORS.length)));
        }
        rows(g, rows, x, 52, w, 14, text);
        if (o == CURSOR) {
            Draw.round(g, x, 172, w - 6, 44, Config.get("radius") / 2 + 1, Draw.argb(255, Config.get("button")));
            Draw.label(g, "Podgląd", x + 8, 176, 60, Draw.argb(255, Config.get("text")));
            CursorArt.draw(g, x + (w - 6) / 2, 190);
        }
        if (e != null && rows.size() <= 6) Elements.preview(g, minecraft, e, x + 4, 194);
    }
}
