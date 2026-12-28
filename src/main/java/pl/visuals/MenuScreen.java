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
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Menu moda (prawy Shift): kategorie z ikonami, karty funkcji, suwaki, opisy i szukajka. */
public class MenuScreen extends ThemedScreen {
    static final int W = 460, H = 276, SIDE_W = 104, CX = 120, CW = 332, TOP = 36, BOTTOM = 238;
    // Indeksy jak Config.CATEGORIES
    static final int VISUALS = 0, PLAYER = 1, WORLD = 2, ANIM = 3, ITEMS = 4, HUDCAT = 5, SPECIAL = 6, COLORS = 7,
            INTERFACE = 8, SETTINGS = 9;

    private static final Config.Option[][] MODULES = {
            {HITCOLOR, HIT, KILL, KILLSOUND, HITSOUND, DAMAGE, FULLBRIGHT, LOWFIRE, WATER, ZOOM, CROSSHAIR, TRAIL, HAT, BODYGLOW,
                    OUTLINE, WATERFX, HEARTS, JUMPFX, LANDFX, SPRINTFX, HURTFX, BREAKFX, CRITFX, TPFX, XPFX,
                    RAINFX, LEAVES, CRYSTALFX, PORTALFX, CHESTLINE, CHESTFX, ELYTRAFX, ENCHGLOW, ORBIT, SOULFX,
                    FOOTSTEP, STARTRAIL, HEARTAURA, ELECTRIC, FIREFLIES, GALAXY, TRAILAURA, ITEMGLOW, BREAKOVERLAY},
            {CHAMS, PLAYEROUTLINE, FAKESHADOW, MIRROR, SILHOUETTE, ANIMSKIN, DISSOLVE, SPAWNANIM},
            {COLORFOG, SUNRAYS, BUBBLES, LAVAGLOW, NETHERSKY, ENDSKY, AMBIENT, BLOCKHL},
            {SMOOTHINV, SMOOTHHOTBAR, MENUTRANS, BTNANIM, SMOOTHHP, SMOOTHBOSS, CHATANIM, HANDSWAY, SWORDANIM, EATANIM, CROUCHANIM, CAMERA, FREELOOK, LANDCAM, TOTEMANIM, SCREENSHOT, SLOTFX, XPBAR, ADVFX},
            {ENCHCOLOR, RARITYBORDER, NAMEBG, TOOLTIP, TOOLTIPANIM, DURABAR, MAPFRAME, BOOKGUI},
            {FPS, CPS, RAM, COORDS, KEYS, ARMOR, POTION, TARGET, COMBO, COMPASS, CLOCK, BIOME, PING, WORLDTIME,
                    WEATHER, ARROWS, TOTEMS, HEALTHBAR, SPRINT, WATERMARK, DURABILITY, DMGNUM, SESSION, WORLDINFO,
                    DIRARROW, INVPREVIEW, COOLDOWN, DIRHUD, WORLDAGE, LIGHT, CHUNKS, ENTCOUNT, BLOCKCOUNT, FPSGRAPH, MEMGRAPH,
                    SPEEDO, LOOKAT, FOODHUD},
            {RETRO, PIXELFILTER, VIGNETTE, COLORBLIND, CRT, NVTINT, SCREENBORDER, CINEMATIC},
            {},
            {CURSOR, SCREENANIM, TITLEBG, PAUSEANIM, TITLEANIM, INVDECO, NOTIFY, BLUR, FONT},
            {},
    };

    private record Slider(String key, int min, int max, int by) {}

    private record Row(String label, Config.Option option, Supplier<String> value, int swatch, IntConsumer action,
                       Slider slider) {}

    private static final String[] PMODES = {"Kolor motywu", "Tęcza", "Losowe", "Zależne od czasu"};
    private static final String VERSION = FabricLoader.getInstance().getModContainer("skwmods")
            .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");
    private static ItemStack[] icons;
    private static int presetIndex;
    private static int category;
    private static Config.Option details;
    private static boolean showFavs;
    /** Funkcja, ktorej klawisz jest wlasnie ustawiany (czekamy na nacisniecie). */
    private static Config.Option binding;

    private final Map<Config.Option, Float> knobs = new HashMap<>();
    private final Map<Integer, Float> hover = new HashMap<>();
    private final StringBuilder search = new StringBuilder();
    private final boolean[] keys = new boolean[GLFW.GLFW_KEY_LAST + 1];
    private float open;
    private float pillY = -100;
    private boolean closing;
    private long last = System.currentTimeMillis(), toastUntil, backspaceAt, pageStart;
    private int pageKey = -1;
    private String toast = "", hoverInfo = "", dragKey;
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

    /** Do testu w CI: pokazuje liste ulubionych. */
    void showFavorites() {
        showFavs = true;
        details = null;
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
    public boolean shouldCloseOnEsc() {
        return binding == null;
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
        if (binding != null) {
            capture();
            return;
        }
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

    // Czeka na nacisniecie klawisza dla funkcji; Esc anuluje, Backspace i Delete czyszcza
    private void capture() {
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            boolean pressed = down(key);
            boolean fresh = pressed && !keys[key];
            keys[key] = pressed;
            if (!fresh) continue;
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                binding = null;
                return;
            }
            boolean clear = key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE;
            Config.set("k." + binding.name(), clear ? 0 : key);
            Config.save();
            toast(clear ? binding.label + ": usunięto klawisz" : binding.label + ": " + Binds.name(key));
            binding = null;
            return;
        }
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

        float scale = Math.min(Config.get("guiScale") / 100f, Math.min((width - 8f) / W, (height - 8f) / H));
        float eased = 1 - (1 - open) * (1 - open) * (1 - open);
        float shown = scale * (0.85f + 0.15f * eased);
        float left = (width - W * shown) / 2, top = (height - H * shown) / 2;
        input((int) ((mouseX - left) / shown), (int) ((mouseY - top) / shown));
        if (closing) click = rightClick = false;

        Gfx.push(g, left, top, shown);
        panel(g, W, H, now);
        Gfx.pop(g);

        if (now < toastUntil) {
            int tw = Draw.width(toast) + 20;
            Draw.round(g, (width - tw) / 2, height - 30, tw, 20, Config.get("radius"),
                    Draw.argb(235, Config.get("button")));
            Draw.text(g, toast, (width - tw) / 2 + 10, height - 24, Draw.argb(255, Config.get("text")));
        }
    }

    private static ItemStack[] icons() {
        if (icons == null) {
            icons = new ItemStack[]{new ItemStack(Items.NETHER_STAR), new ItemStack(Items.PLAYER_HEAD),
                    new ItemStack(Items.GRASS_BLOCK), new ItemStack(Items.CLOCK), new ItemStack(Items.DIAMOND_SWORD),
                    new ItemStack(Items.COMPASS), new ItemStack(Items.ENDER_EYE), new ItemStack(Items.PAINTING),
                    new ItemStack(Items.WRITABLE_BOOK), new ItemStack(Items.REDSTONE)};
        }
        return icons;
    }

    private static int enabled(int id) {
        int n = 0;
        for (Config.Option o : MODULES[id]) if (o.on) n++;
        return n;
    }

    private void panel(GuiGraphics g, int w, int h, long now) {
        int radius = Config.get("radius"), alpha = Config.get("opacity") * 255 / 100;
        int text = Draw.argb(255, Config.get("text"));
        int grey = Draw.argb(255, Draw.mix(Config.get("text"), Config.get("background"), 0.4f));
        hoverInfo = "";

        // Miekka poswiata wokol panelu
        for (int i = 4; i >= 1; i--) {
            Draw.round(g, -i * 2, -i * 2, w + i * 4, h + i * 4, radius + i * 2, Draw.argb(12 + (5 - i) * 4, Draw.accent(0.5f)));
        }
        Draw.round(g, -1, -1, w + 2, h + 2, radius + 1, Draw.argb(alpha, Draw.accent(0.5f)));
        Draw.round(g, 0, 0, w, h, radius, Draw.argb(alpha, Config.get("background")));
        Draw.gradient(g, radius, 0, w - radius * 2, 2, 255);
        Draw.round(g, 6, 32, SIDE_W + 4, h - 38, radius / 2 + 2,
                Draw.argb(alpha, Draw.mix(Config.get("background"), 0x000000, 0.3f)));
        g.fillGradient(0, 2, w, 30, Draw.argb(44, Draw.accent(0.2f)), Draw.argb(0, Draw.accent(0.2f)));
        TitleArt.logo(g, 14, 7, 2f, Draw.accent(0.4f));
        Draw.label(g, "v" + VERSION.split("\\+")[0] + " · " + VisualsMod.MENU_KEYS[Config.get("menukey")].replace(" (tap)", ""), 14, 23, 100, grey);

        boolean searching = search.length() > 0;
        boolean noPill = searching || showFavs;
        float targetY = -40;
        for (int s2 = 0; s2 < Config.CATEGORIES.length; s2++) {
            if (!noPill && Config.get("cat" + s2) == category) targetY = 36 + s2 * 21;
        }
        if (pillY < -90) pillY = targetY;
        pillY += (targetY - pillY) * Math.min(1f, 0.3f * Config.get("animSpeed") / 100f);
        if (!noPill) {
            int py = Math.round(pillY);
            Draw.round(g, 8, py, SIDE_W, 19, radius / 2 + 2, Draw.argb(255, Draw.accent(py / 210f)));
            g.fill(8, py + 4, 10, py + 15, 0xFFFFFFFF);
        }
        for (int slot = 0; slot < Config.CATEGORIES.length; slot++) {
            int id = Config.get("cat" + slot), y = 36 + slot * 21;
            boolean active = id == category && !noPill;
            float t = hover.getOrDefault(slot, 0f);
            t += ((hovered(8, y, SIDE_W, 19) ? 1f : 0f) - t) * 0.25f;
            hover.put(slot, t);
            if (!active && t > 0.02f) {
                Draw.round(g, 8, y, SIDE_W, 19, radius / 2 + 2, Draw.argb((int) (t * 200), Config.get("button")));
            }
            if (minecraft.level != null) {
                g.renderItem(icons()[id], 13, y + 1);
            } else {
                Draw.round(g, 15, y + 4, 10, 10, 3, Draw.argb(255, Draw.accent(id / 10f)));
            }
            Draw.label(g, Config.CATEGORIES[id], 33 + Math.round(t * 2), y + 6, 54, active ? text : grey);
            int count = MODULES[id].length == 0 ? 0 : enabled(id);
            if (count > 0) {
                String badge = String.valueOf(count);
                Draw.label(g, badge, 8 + SIDE_W - 6 - Draw.width(badge), y + 6, 20, active ? text : grey);
            }
            if (pressed(8, y, SIDE_W, 19) != 0) {
                category = id;
                details = null;
                showFavs = false;
                search.setLength(0);
                scroll = 0;
            }
        }
        if (button(g, "Zamknij", 8, h - 24, SIDE_W, Config.get("text")) != 0) onClose();

        Draw.round(g, CX, 8, CW - 86, 18, radius / 2, Draw.argb(255, Config.get("button")));
        boolean blink = now / 500 % 2 == 0;
        Draw.label(g, search.length() == 0 ? "Szukaj funkcji... (zacznij pisać)" : search + (blink ? "_" : ""),
                CX + 7, 13, CW - 100, search.length() == 0 ? grey : text);
        int fx = CX + CW - 82;
        boolean favOver = hovered(fx, 8, 82, 18);
        Draw.round(g, fx, 8, 82, 18, radius / 2, Draw.argb(255, showFavs ? Draw.accent(0.5f)
                : favOver ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.35f) : Config.get("button")));
        Draw.star(g, fx + 7, 13, showFavs ? 0xFFFFFFFF : 0xFFFFD166);
        Draw.label(g, "Ulubione", fx + 20, 13, 58, showFavs ? text : grey);
        if (pressed(fx, 8, 82, 18) != 0) {
            showFavs = !showFavs;
            details = null;
            search.setLength(0);
            scroll = 0;
        }

        int key = category + 20 * (details == null ? 0 : 1 + details.ordinal()) + (searching ? 100000 : 0)
                + (showFavs ? 200000 : 0);
        if (key != pageKey) {
            pageKey = key;
            pageStart = now;
        }

        if (details != null && !searching) {
            module(g, text);
        } else if (searching) {
            List<Config.Option> found = new ArrayList<>();
            String query = plain(search.toString());
            for (Config.Option o : Config.Option.values()) if (plain(o.label).contains(query)) found.add(o);
            cards(g, found, TOP, text, grey);
        } else if (showFavs) {
            List<Config.Option> favs = new ArrayList<>();
            for (Config.Option o : Config.Option.values()) if (Config.get("f." + o.name()) == 1) favs.add(o);
            if (favs.isEmpty()) {
                Draw.label(g, "Brak ulubionych. Kliknij gwiazdkę przy funkcji, żeby ją tu przypiąć.", CX + 4,
                        TOP + 10, CW - 8, grey);
            } else {
                cards(g, favs, TOP, text, grey);
            }
        } else if (MODULES[category].length == 0) {
            rows(g, category == COLORS ? colorRows() : settingRows(), TOP, text);
        } else if (category == HUDCAT) {
            if (button(g, "Otwórz HUD Editor", CX, TOP, CW, Draw.accent(0.5f)) != 0) {
                minecraft.setScreen(new HudEditorScreen(this));
            }
            cards(g, List.of(MODULES[HUDCAT]), TOP + 24, text, grey);
        } else {
            cards(g, List.of(MODULES[category]), TOP, text, grey);
        }

        // Plynne wejscie zawartosci po zmianie strony
        float fade = Math.min(1f, (now - pageStart) / 170f);
        if (fade < 1f) {
            Draw.round(g, CX - 2, TOP - 2, CW + 4, BOTTOM - TOP + 6, radius / 2,
                    Draw.argb(Math.round(235 * (1 - fade) * (1 - fade)), Config.get("background")));
        }

        // Stopka: opis funkcji pod kursorem albo podpowiedz, po prawej licznik wlaczonych
        int total = 0, on = 0;
        for (Config.Option o : Config.Option.values()) {
            total++;
            if (o.on) on++;
        }
        String counter = "Włączone: " + on + "/" + total;
        Draw.label(g, counter, CX + CW - Draw.width(counter), h - 19, 110, grey);
        Draw.label(g, hoverInfo.isEmpty() ? "Kliknij nazwę, aby otworzyć ustawienia. Gwiazdka = ulubione." : hoverInfo, CX, h - 19,
                CW - 118, hoverInfo.isEmpty() ? grey : text);
    }

    // Dwie kolumny; przewijanie po calych wierszach, wiec bez przycinania
    private void cards(GuiGraphics g, List<Config.Option> list, int y, int text, int grey) {
        int visible = (BOTTOM - y) / 26;
        maxScroll = Math.max(0, (list.size() + 1) / 2 - visible);
        scroll = Math.min(scroll, maxScroll);
        int cardW = (CW - 10) / 2, radius = Config.get("radius") / 2 + 1;
        for (int i = scroll * 2; i < Math.min(list.size(), (scroll + visible) * 2); i++) {
            Config.Option o = list.get(i);
            int cx = CX + (i % 2) * (cardW + 4), cy = y + ((i / 2) - scroll) * 26;
            boolean over = hovered(cx, cy, cardW, 23);
            if (over) hoverInfo = Info.of(o);
            Draw.round(g, cx, cy, cardW, 23, radius, Draw.argb(255,
                    over ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.25f) : Config.get("button")));
            if (o.on) Draw.round(g, cx, cy + 4, 3, 15, 1, Draw.argb(255, Draw.accent((i % 8) / 8f)));
            Draw.label(g, o.label, cx + 9, cy + 8, cardW - 56, o.on ? text : grey);
            boolean fav = Config.get("f." + o.name()) == 1;
            Draw.star(g, cx + cardW - 44, cy + 8, fav ? 0xFFFFD166 : Draw.argb(over ? 150 : 60, 0xFFFFFF));
            toggle(g, o, cx + cardW - 26, cy + 6);
            if (pressed(cx + cardW - 30, cy, 30, 23) != 0) {
                o.on = !o.on;
                Config.save();
                toast(o.label + (o.on ? ": włączone" : ": wyłączone"));
            } else if (pressed(cx + cardW - 48, cy, 18, 23) != 0) {
                Config.set("f." + o.name(), fav ? 0 : 1);
                Config.save();
                toast(o.label + (fav ? ": usunięto z ulubionych" : ": dodano do ulubionych"));
            } else if (pressed(cx, cy, cardW - 48, 23) != 0) {
                details = o;
                search.setLength(0);
                scroll = 0;
            }
        }
        scrollbar(g, CX + CW - 3, y, visible * 26 - 3, visible);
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

    private void rows(GuiGraphics g, List<Row> rows, int y, int text) {
        int w = CW, x = CX;
        int visible = Math.max(1, (BOTTOM + 6 - y) / 23);
        maxScroll = Math.max(0, rows.size() - visible);
        scroll = Math.min(scroll, maxScroll);
        for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++) {
            Row row = rows.get(i);
            int ry = y + (i - scroll) * 23;
            Draw.round(g, x, ry, w - 6, 20, Config.get("radius") / 2 + 1, Draw.argb(255, hovered(x, ry, w - 6, 20)
                    ? Draw.mix(Config.get("button"), Draw.accent(0.5f), 0.25f) : Config.get("button")));
            Draw.label(g, row.label(), x + 7, ry + 6, w / 2 - 20, text);
            int labelWidth = w - 6;
            if (row.option() != null) {
                toggle(g, row.option(), x + w - 32, ry + 5);
            } else if (row.value() != null) {
                String value = row.value().get();
                int vx = x + w - 14 - Math.min(w / 2 - 30,
                        Math.round(Draw.width(value) * Config.get("textScale") / 100f));
                Draw.label(g, value, vx, ry + 6, w / 2 - 30, Draw.argb(255, Draw.accent(0.6f)));
                if (row.swatch() >= 0) Draw.round(g, vx - 15, ry + 5, 10, 10, 3, Draw.argb(255, row.swatch()));
            }
            if (row.slider() != null) {
                Slider s = row.slider();
                int tx = x + (w - 6) * 45 / 100, tw = (w - 6) * 30 / 100;
                int span = Math.max(1, s.max() - s.min());
                float frac = (Config.get(s.key()) - s.min()) / (float) span;
                int filled = Math.round(tw * frac);
                Draw.round(g, tx, ry + 8, tw, 4, 2, Draw.argb(255, 0x3A3A4E));
                Draw.round(g, tx, ry + 8, Math.max(2, filled), 4, 2, Draw.argb(255, Draw.accent(frac)));
                Draw.round(g, tx + filled - 4, ry + 5, 8, 10, 4, 0xFFFFFFFF);
                if (click && hovered(tx - 5, ry, tw + 10, 20)) {
                    dragKey = s.key();
                    click = false;
                }
                if (s.key().equals(dragKey)) {
                    if (mouseDown) {
                        float f = Math.max(0f, Math.min(1f, (mx - tx) / (float) tw));
                        int v = s.min() + Math.round(f * span / s.by()) * s.by();
                        Config.set(s.key(), Math.max(s.min(), Math.min(s.max(), v)));
                    } else {
                        dragKey = null;
                        Config.save();
                    }
                }
                labelWidth = tx - 5 - x;
            }
            int direction = pressed(x, ry, labelWidth, 20);
            if (direction != 0) {
                row.action().accept(direction);
                Config.save();
            }
        }
        scrollbar(g, x + w - 3, y, visible * 23 - 3, visible);
    }

    private static Row value(String label, Supplier<String> value, int swatch, IntConsumer action) {
        return new Row(label, null, value, swatch, action, null);
    }

    private static int cycle(int now, int direction, int size) {
        return Math.floorMod(now + direction, size);
    }

    private static int step(int now, int direction, int by, int min, int max) {
        int next = now + direction * by;
        return next > max ? min : next < min ? max : next;
    }

    private static Row number(String label, String key, int by, int min, int max, String unit) {
        return new Row(label, null, () -> Config.get(key) + unit, -1,
                d -> Config.set(key, step(Config.get(key), d, by, min, max)), new Slider(key, min, max, by));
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
        rows.add(value("Klawisz menu", () -> VisualsMod.MENU_KEYS[Config.get("menukey")], -1,
                d -> Config.set("menukey", cycle(Config.get("menukey"), d, VisualsMod.MENU_KEYS.length))));
        rows.add(value("Preset efektów", () -> Config.PRESET_NAMES[presetIndex], -1, d -> {
            presetIndex = cycle(presetIndex, d, Config.PRESET_NAMES.length);
            Config.preset(presetIndex);
            toast("Preset: " + Config.PRESET_NAMES[presetIndex]);
        }));
        rows.add(value("Styl HUD", () -> Draw.HUD_STYLES[Config.get("hudstyle")], -1,
                d -> Config.set("hudstyle", cycle(Config.get("hudstyle"), d, Draw.HUD_STYLES.length))));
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

    private static List<String> wrap(String text, int maxPx) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Draw.width(next) > maxPx && lines.size() < 1) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(next);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private void module(GuiGraphics g, int text) {
        Config.Option o = details;
        int grey = Draw.argb(255, Draw.mix(Config.get("text"), Config.get("background"), 0.4f));
        if (button(g, "< Wróć", CX, TOP, 60, Config.get("text")) != 0) {
            details = null;
            scroll = 0;
            return;
        }
        Draw.label(g, o.label, CX + 68, TOP + 5, CW - 70, Draw.argb(255, Draw.accent(0.4f)));
        int y = TOP + 24;
        for (String line : wrap(Info.of(o), (int) (CW * 100f / Config.get("textScale")))) {
            Draw.label(g, line, CX + 2, y, CW - 4, grey);
            y += 10;
        }
        y += 4;

        List<Row> rows = new ArrayList<>();
        rows.add(new Row("Włączone", o, null, -1, d -> o.on = !o.on, null));
        rows.add(value("Klawisz (PPM czyści)", () -> binding == o ? "Naciśnij klawisz... (Esc anuluje)"
                : Binds.name(Config.get("k." + o.name())), -1, d -> {
            if (d < 0) {
                Config.set("k." + o.name(), 0);
                toast(o.label + ": usunięto klawisz");
            } else {
                binding = o;
            }
        }));
        rows.add(value("Ulubione", () -> Config.get("f." + o.name()) == 1 ? "Tak" : "Nie", -1,
                d -> Config.set("f." + o.name(), 1 - Config.get("f." + o.name()))));
        Elements.Element e = Elements.byOption(o);
        if (e != null) {
            rows.add(value("Kolor tekstu", () -> Elements.PALETTE_NAMES[e.color],
                    e.color == 0 ? -1 : Elements.PALETTE[e.color],
                    d -> e.color = cycle(e.color, d, Elements.PALETTE.length)));
            rows.add(value("Rozmiar", () -> e.scale + "%", -1, d -> e.scale = step(e.scale, d, 10, 50, 300)));
            rows.add(value("Tło", () -> e.alpha + "%", -1, d -> e.alpha = step(e.alpha, d, 10, 0, 100)));
            rows.add(value("Styl HUD", () -> Draw.HUD_STYLES[Config.get("hudstyle")], -1,
                    d -> Config.set("hudstyle", cycle(Config.get("hudstyle"), d, Draw.HUD_STYLES.length))));
            rows.add(number("Odstępy HUD", "spacing", 1, 0, 10, " px"));
            rows.add(value("Domyślna pozycja", () -> ">", -1, d -> {
                e.reset();
                toast("Przywrócono " + o.label);
            }));
        }
        if (Fx.FX.contains(o)) {
            rows.add(number("Siła efektu", "i." + o.name(), 10, 10, 200, "%"));
            if (Fx.hasColor(o)) {
                String key = "c." + o.name();
                rows.add(value("Kolor efektu", () -> Fx.COLOR_NAMES[Config.get(key)],
                        Config.get(key) >= 2 ? Fx.color(o, 0f) : -1,
                        d -> Config.set(key, cycle(Config.get(key), d, Fx.COLOR_NAMES.length))));
            }
            String[] modes = Fx.MODES.get(o);
            if (modes != null) {
                String key = "m." + o.name();
                rows.add(value("Tryb", () -> modes[Math.min(modes.length - 1, Config.get(key))], -1,
                        d -> Config.set(key, cycle(Config.get(key), d, modes.length))));
            }
        }
        if (Config.PARTICLE_OPTIONS.contains(o)) {
            rows.add(number("Gęstość cząsteczek", "density", 10, 10, 300, "%"));
            rows.add(value("Kolory cząsteczek", () -> PMODES[Config.get("pmode")], -1,
                    d -> Config.set("pmode", cycle(Config.get("pmode"), d, PMODES.length))));
        }
        if (o == KILLSOUND || o == HITSOUND) {
            String kind = o == KILLSOUND ? "kill" : "hit", key = o == KILLSOUND ? "ksel" : "hsel";
            rows.add(number("Głośność", "kvol", 10, 0, 100, "%"));
            rows.add(value("Dźwięk", () -> Sounds.label(kind), -1,
                    d -> Config.set(key, cycle(Config.get(key), d, Sounds.choices(kind)))));
            rows.add(value("Odtwórz próbkę", () -> ">", -1, d -> Sounds.play(kind, true)));
            rows.add(value("Folder na pliki", () -> "kliknij", -1,
                    d -> toast("Wrzuć .wav lub .ogg do " + Sounds.folder() + kind)));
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
        rows(g, rows, y, text);
        int below = y + Math.min(rows.size(), Math.max(1, (BOTTOM + 6 - y) / 23)) * 23 + 3;
        if (o == CURSOR && below + 44 <= H - 24) {
            Draw.round(g, CX, below, CW - 6, 44, Config.get("radius") / 2 + 1, Draw.argb(255, Config.get("button")));
            Draw.label(g, "Podgląd", CX + 8, below + 4, 60, Draw.argb(255, Config.get("text")));
            CursorArt.draw(g, CX + (CW - 6) / 2, below + 18);
        }
        if (e != null && below + 30 <= H - 24) Elements.preview(g, minecraft, e, CX + 4, below);
    }
}
