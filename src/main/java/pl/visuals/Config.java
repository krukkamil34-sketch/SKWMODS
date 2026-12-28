package pl.visuals;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public enum Option {
        KEYS("Keystrokes 2.0", true), COMBO("Combo Counter", true), HITCOLOR("Hit Color", true),
        ARMOR("Armor HUD", true), POTION("Potion HUD", true), TARGET("Target HUD", true),
        SPRINT("Toggle Sprint", false), ZOOM("Zoom (C)", true), FPS("Licznik FPS", true),
        CROSSHAIR("Custom Crosshair", false), COORDS("Koordynaty", true), TRAIL("Ślad za graczem", false),
        HAT("Kapelusz (F5)", false), HIT("Cząsteczki hit", true),
        FULLBRIGHT("Fullbright", false), DAMAGE("Damage Tint", true), LOWFIRE("Low Fire", false),
        WATER("Clear Water", false), TOTEMANIM("Animacja totemu", true), COMPASS("Kompas", true),
        CLOCK("Zegar", true), BIOME("Biom", true), DURABILITY("Alarm zużycia", true),
        ARROWS("Licznik strzał", true), PING("Ping", true), WORLDTIME("Czas w świecie", false),
        TOTEMS("Licznik totemów", true), KILL("Kill Effects", true), WEATHER("Pogoda", false),
        SCREENSHOT("Animacja screena", true),
        BODYGLOW("Świecenie postaci", false), WATERFX("Wejście do wody", true), HEARTS("Serduszka", false),
        JUMPFX("Efekt skoku", true), LANDFX("Efekt lądowania", true), SPRINTFX("Kolorowy sprint", false),
        HURTFX("Cząstki obrażeń", true), BREAKFX("Niszczenie bloku", true), CRITFX("Kolorowy kryt", true),
        TPFX("Teleportacja", true), XPFX("Zbieranie XP", true), RAINFX("Więcej deszczu", false),
        HEALTHBAR("Smooth Health", false), SLOTFX("Animacja slotu", true), DMGNUM("Damage Numbers", true),
        WATERMARK("Gradient SKW", true), NOTIFY("Powiadomienia", true),
        HANDSWAY("Ruch rąk", true), SWORDANIM("Animacja miecza", true), EATANIM("Jedzenie i picie", true),
        CROUCHANIM("Kucanie", true), ELYTRAFX("Smugi Elytry", true), OUTLINE("Tęczowy obrys", false),
        CAMERA("Dynamiczna kamera", false),
        LEAVES("Spadające liście", false), CRYSTALFX("Kryształy Endu", true), PORTALFX("Portale", true),
        CHESTLINE("Obrys skrzyń", true), CHESTFX("Otwarcie skrzyni", true), ENCHGLOW("Blask enchantów", true),
        XPBAR("Animowany XP", true), ADVFX("Efekt osiągnięcia", true), PAUSEANIM("Animowana pauza", true),
        TITLEANIM("Ekran tytułowy", true),
        CPS("CPS", true), RAM("Pamięć RAM", true), INVDECO("Ozdoba ekwipunku", true),
        CURSOR("Własny kursor", true), BLUR("Rozmycie tła", true), FONT("Czcionka Unicode", false),
        ORBIT("Orbit Particles", false), SOULFX("Soul Effect", false), FOOTSTEP("Ślady stóp", false),
        STARTRAIL("Star Trail", false), HEARTAURA("Heart Aura", false), ELECTRIC("Electric Aura", false),
        FIREFLIES("Świetliki", false), GALAXY("Galaxy Particles", false), TRAILAURA("Trail Aura", false),
        ITEMGLOW("Poświata przedmiotów", true), BREAKOVERLAY("Obrys niszczenia", false),
        LANDCAM("Kamera przy lądowaniu", true), SESSION("Session Info", false), WORLDINFO("World Info", false),
        DIRARROW("Strzałka kierunku", false), INVPREVIEW("Podgląd ekwipunku", false),
        COOLDOWN("Cooldown HUD", false), TITLEBG("Własny ekran tytułowy", true),
        FREELOOK("Freelook", true), SCREENANIM("Animacje ekranów", true),

        // Player Visuals
        CHAMS("Player Chams", false), PLAYEROUTLINE("Player Outline", false), FAKESHADOW("Fake Shadow", false),
        MIRROR("Mirror Player", false), SILHOUETTE("Player Silhouette", false), ANIMSKIN("Animated Skin", false),
        DISSOLVE("Dissolve Effect", false), SPAWNANIM("Spawn Animation", false),
        // World Visuals
        COLORFOG("Colored Fog", false), SUNRAYS("Sun Rays", false), BUBBLES("Underwater Bubbles", false),
        LAVAGLOW("Lava Glow", false), NETHERSKY("Custom Nether Sky", false), ENDSKY("End Sky Customizer", false),
        AMBIENT("Ambient Particles", false), BLOCKHL("Block Highlight", false),
        // Animacje
        SMOOTHINV("Smooth Inventory", true), SMOOTHHOTBAR("Smooth Hotbar Switching", true),
        MENUTRANS("Menu Transition", true), BTNANIM("Animated Buttons", true),
        SMOOTHHP("Smooth Health Change", false), SMOOTHBOSS("Smooth Boss Bar", false),
        CHATANIM("Animated Chat Messages", false),
        // Item Visuals
        ENCHCOLOR("Item Enchantment Color", false), RARITYBORDER("Item Rarity Border", false),
        NAMEBG("Item Name Background", false), TOOLTIP("Custom Item Tooltip", false),
        TOOLTIPANIM("Animated Item Tooltip", false), DURABAR("Item Durability Bar Color", false),
        MAPFRAME("Custom Map Frame", false), BOOKGUI("Custom Book GUI", false),
        // HUD Extras
        DIRHUD("Direction HUD", false), WORLDAGE("World Age HUD", false), LIGHT("Light Level HUD", false),
        CHUNKS("Chunk Border HUD", false), ENTCOUNT("Entity Counter", false), BLOCKCOUNT("Block Counter", false),
        FPSGRAPH("FPS Graph", false), MEMGRAPH("Memory Graph", false),
        // Bardziej nietypowe
        RETRO("Retro Mode", false), PIXELFILTER("Pixel Filter", false), VIGNETTE("Vignette Customizer", false),
        COLORBLIND("Color Blind Modes", false), CRT("CRT Effect", false), NVTINT("Night Vision Tint", false),
        SCREENBORDER("Screenshot Border", false), CINEMATIC("Cinematic Bars", false),
        KILLSOUND("Kill Sound", true), HITSOUND("Hit Sound", false),
        SPEEDO("Speedometer", false), LOOKAT("Looking At", false), FOODHUD("Food & Saturation", false);

        public final String label;
        public boolean on;

        Option(String label, boolean on) { this.label = label; this.on = on; }
    }

    public static final String[] COLOR_NAMES = {"Czerwony", "Zielony", "Niebieski", "Fioletowy", "Biały"};
    public static final int[] COLORS = {0xFF3355, 0x33FF77, 0x3399FF, 0xAA55FF, 0xFFFFFF};
    public static final String[] CROSSHAIR_NAMES = {"Kropka", "Krzyżyk", "Kwadrat"};
    public static final String[] COORD_NAMES = {"Jedna linia", "Trzy linie", "Z Netherem"};
    public static int coordStyle = 0;
    public static int hitColor = 0, crosshairColor = 1, crosshairStyle = 1;

    public static final String[] MODE_NAMES = {"Static Color", "Two Color Gradient", "Animated Gradient",
            "Rainbow Mode", "RGB Mode"};
    public static final String[] CATEGORIES = {"Visuals", "Gracz", "Świat", "Animacje", "Przedmioty", "HUD",
            "Specjalne", "Kolory", "Interfejs", "Ustawienia"};
    public static final String[] THEMES = {"Purple", "Ocean", "Green", "Pink", "Red", "Neon", "Sunset", "Gold", "Mono"};
    // glowny, drugi, tlo, przyciski, zaznaczenie, tekst
    private static final int[][] THEME_COLORS = {
            {0x8B5CF6, 0xD946EF, 0x141420, 0x242436, 0x34D399, 0xFFFFFF},
            {0x0EA5E9, 0x22D3EE, 0x0B1622, 0x16283A, 0x38BDF8, 0xE8F6FF},
            {0x22C55E, 0xA3E635, 0x0D1710, 0x1A2B1F, 0x4ADE80, 0xEEFFF2},
            {0xEC4899, 0xF9A8D4, 0x1E0F19, 0x331B2B, 0xF472B6, 0xFFF0F8},
            {0xEF4444, 0xF97316, 0x1C0F0F, 0x311B1B, 0xFB7185, 0xFFF1F1},
            {0x00F5D4, 0xF15BB5, 0x0A0F1F, 0x15203A, 0xFEE440, 0xEFFFFB},
            {0xFF7A18, 0xFF3D81, 0x1B0F14, 0x2E1A22, 0xFFC857, 0xFFF4EA},
            {0xF5C542, 0xFFE9A8, 0x17140C, 0x2A2616, 0xFFD166, 0xFFF8E1},
            {0xE5E7EB, 0x9CA3AF, 0x111113, 0x1F2023, 0xFFFFFF, 0xF3F4F6},
    };

    /** Ustawienia liczbowe motywu i menu; wartosci to indeksy lub procenty. */
    private static final Map<String, Integer> VALUES = new HashMap<>();
    private static final Map<String, Integer> DEFAULTS = new HashMap<>();

    static {
        def("theme", 0);
        applyColors(0, DEFAULTS);
        def("opacity", 90);
        def("radius", 8);
        def("textScale", 100);
        def("guiScale", 100);
        def("animSpeed", 100);
        def("mode", 1);
        def("spacing", 2);
        def("pmode", 1);
        def("menukey", 1);
        def("kvol", 80);
        def("ksel", 0);
        def("hsel", 0);
        def("cshape", 0);
        def("ccolor", 1);
        def("csize", 100);
        def("coutline", 1);
        def("flkey", 0);
        def("density", 100);
        def("profile", 1);
        def("hudstyle", 0);
        for (int i = 0; i < CATEGORIES.length; i++) def("cat" + i, i);
        // Sila, kolor i tryb kazdej funkcji (uzywane przez nowe efekty)
        for (Option o : Option.values()) {
            def("i." + o.name(), 100);
            def("c." + o.name(), Fx.defaultColor(o));
            def("m." + o.name(), 0);
            def("k." + o.name(), 0);
            def("f." + o.name(), 0);
        }
    }

    private static void def(String key, int value) {
        DEFAULTS.put(key, value);
    }

    private static void applyColors(int theme, Map<String, Integer> into) {
        String[] keys = {"main", "second", "background", "button", "highlight", "text"};
        for (int i = 0; i < keys.length; i++) into.put(keys[i], THEME_COLORS[theme][i]);
    }

    public static int get(String key) {
        return VALUES.getOrDefault(key, DEFAULTS.getOrDefault(key, 0));
    }

    public static void set(String key, int value) {
        VALUES.put(key, value);
    }

    public static void theme(int index) {
        set("theme", index);
        applyColors(index, VALUES);
    }

    private static final Path DIR = FabricLoader.getInstance().getConfigDir();
    private static final Path FILE = DIR.resolve("skwmods.properties");
    private static final Set<Option> DEFAULT_ON = EnumSet.noneOf(Option.class);

    static {
        for (Option o : Option.values()) if (o.on) DEFAULT_ON.add(o);
    }

    private static Properties snapshot() {
        Properties p = new Properties();
        for (Option o : Option.values()) p.setProperty(o.name(), String.valueOf(o.on));
        VALUES.forEach((k, v) -> p.setProperty("v." + k, String.valueOf(v)));
        p.setProperty("hitColor", String.valueOf(hitColor));
        p.setProperty("crosshairColor", String.valueOf(crosshairColor));
        p.setProperty("crosshairStyle", String.valueOf(crosshairStyle));
        p.setProperty("coordStyle", String.valueOf(coordStyle));
        Elements.save(p);
        return p;
    }

    private static void apply(Properties p) {
        reset();
        for (Option o : Option.values()) o.on = Boolean.parseBoolean(p.getProperty(o.name(), String.valueOf(o.on)));
        for (String key : p.stringPropertyNames()) {
            if (!key.startsWith("v.")) continue;
            try {
                VALUES.put(key.substring(2), Integer.parseInt(p.getProperty(key)));
            } catch (NumberFormatException e) {
                System.err.println("[SKW MODS] Zla wartosc: " + key);
            }
        }
        // Zakresy, zeby recznie zmieniony lub zaimportowany plik nie psul menu
        clamp("theme", 0, THEMES.length - 1);
        clamp("mode", 0, MODE_NAMES.length - 1);
        clamp("opacity", 30, 100);
        clamp("radius", 0, 12);
        clamp("textScale", 70, 120);
        clamp("guiScale", 60, 150);
        clamp("animSpeed", 25, 300);
        clamp("spacing", 0, 10);
        clamp("pmode", 0, 3);
        clamp("menukey", 0, 4);
        clamp("kvol", 0, 100);
        clamp("ksel", 0, 99);
        clamp("hsel", 0, 99);
        clamp("cshape", 0, 4);
        clamp("ccolor", 0, 7);
        clamp("csize", 50, 300);
        clamp("coutline", 0, 1);
        clamp("flkey", 0, 4);
        clamp("density", 10, 300);
        clamp("profile", 1, 3);
        clamp("hudstyle", 0, Draw.HUD_STYLES.length - 1);
        for (int i = 0; i < CATEGORIES.length; i++) clamp("cat" + i, 0, CATEGORIES.length - 1);
        for (Option o : Option.values()) {
            clamp("i." + o.name(), 10, 200);
            clamp("c." + o.name(), 0, Fx.COLOR_NAMES.length - 1);
            clamp("m." + o.name(), 0, 9);
            clamp("k." + o.name(), 0, 348);
            clamp("f." + o.name(), 0, 1);
        }
        fixCategories();
        hitColor = index(p, "hitColor", hitColor, COLORS.length);
        crosshairColor = index(p, "crosshairColor", crosshairColor, COLORS.length);
        crosshairStyle = index(p, "crosshairStyle", crosshairStyle, CROSSHAIR_NAMES.length);
        coordStyle = index(p, "coordStyle", coordStyle, COORD_NAMES.length);
        Elements.load(p);
    }

    /** Kazda kategoria ma byc w menu dokladnie raz; stary plik mial tylko 6 pozycji. */
    private static void fixCategories() {
        boolean[] used = new boolean[CATEGORIES.length];
        boolean ok = true;
        for (int i = 0; i < CATEGORIES.length; i++) {
            int id = get("cat" + i);
            if (used[id]) ok = false;
            used[id] = true;
        }
        if (ok) return;
        for (int i = 0; i < CATEGORIES.length; i++) set("cat" + i, i);
    }

    private static void clamp(String key, int min, int max) {
        set(key, Math.max(min, Math.min(max, get(key))));
    }

    public static final String[] PRESET_NAMES = {"Minimalny", "PvP", "Efekty", "Wszystko"};
    public static final Set<Option> PARTICLE_OPTIONS = EnumSet.of(Option.ORBIT, Option.SOULFX, Option.FOOTSTEP,
            Option.STARTRAIL, Option.HEARTAURA, Option.ELECTRIC, Option.FIREFLIES, Option.GALAXY, Option.TRAILAURA,
            Option.ITEMGLOW, Option.BREAKOVERLAY, Option.TRAIL, Option.HEARTS, Option.BODYGLOW,
            Option.FAKESHADOW, Option.SILHOUETTE, Option.ANIMSKIN, Option.DISSOLVE, Option.SPAWNANIM,
            Option.BUBBLES, Option.AMBIENT, Option.BLOCKHL, Option.CHUNKS);

    public static void preset(int index) {
        Set<Option> on = switch (index) {
            case 0 -> EnumSet.of(Option.FPS, Option.CPS, Option.COORDS, Option.BTNANIM, Option.MENUTRANS);
            case 1 -> EnumSet.of(Option.FPS, Option.CPS, Option.KEYS, Option.ARMOR, Option.POTION, Option.TARGET,
                    Option.COMBO, Option.HITCOLOR, Option.DAMAGE, Option.HIT, Option.CRITFX, Option.TOTEMANIM,
                    Option.TOTEMS, Option.ARROWS, Option.PING, Option.COOLDOWN);
            case 2 -> EnumSet.of(Option.FPS, Option.WATERMARK, Option.ORBIT, Option.STARTRAIL, Option.TRAILAURA,
                    Option.FIREFLIES, Option.GALAXY, Option.ITEMGLOW, Option.WATERFX, Option.JUMPFX, Option.LANDFX,
                    Option.SPRINTFX, Option.BREAKFX, Option.TPFX, Option.LEAVES, Option.PORTALFX, Option.CHESTLINE,
                    Option.LANDCAM, Option.SPAWNANIM, Option.BUBBLES, Option.AMBIENT, Option.BLOCKHL,
                    Option.SMOOTHHOTBAR, Option.BTNANIM, Option.MENUTRANS, Option.SMOOTHINV);
            default -> {
                Set<Option> all = EnumSet.allOf(Option.class);
                all.removeAll(EnumSet.of(Option.FULLBRIGHT, Option.WATER, Option.SPRINT, Option.LOWFIRE,
                        Option.FONT, Option.CURSOR));
                // Filtry calego ekranu zmieniaja obraz, wiec nie wchodza do "Wszystko"
                all.removeAll(Fx.SCREEN_FILTERS);
                yield all;
            }
        };
        for (Option o : Option.values()) o.on = on.contains(o);
        save();
    }

    public static void reset() {
        VALUES.clear();
        for (Option o : Option.values()) o.on = DEFAULT_ON.contains(o);
        hitColor = 0;
        crosshairColor = 1;
        crosshairStyle = 1;
        coordStyle = 0;
        Elements.reset();
    }

    private static boolean read(Path file) {
        if (!Files.exists(file)) return false;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
        apply(p);
        return true;
    }

    // Zapis do pliku tymczasowego i przeniesienie, zeby awaria w trakcie nie zostawila uciętego pliku
    private static boolean write(Path file) {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                snapshot().store(out, "SKW MODS");
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.err.println("[SKW MODS] Nie zapisano ustawien: " + e.getMessage());
            return false;
        }
    }

    public static void load() {
        read(FILE);
    }

    public static void save() {
        write(FILE);
    }

    private static Path profile() {
        return DIR.resolve("skwmods-profile" + get("profile") + ".properties");
    }

    public static boolean saveProfile() {
        return write(profile());
    }

    public static boolean loadProfile() {
        int slot = get("profile");
        if (!read(profile())) return false;
        set("profile", slot);
        save();
        return true;
    }

    public static String export() {
        StringWriter out = new StringWriter();
        try {
            snapshot().store(out, null);
        } catch (IOException e) {
            return "";
        }
        return "SKW1:" + Base64.getEncoder().encodeToString(out.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static boolean importFrom(String text) {
        if (text == null || !text.trim().startsWith("SKW1:")) return false;
        Properties p = new Properties();
        try {
            byte[] data = Base64.getDecoder().decode(text.trim().substring(5));
            p.load(new StringReader(new String(data, StandardCharsets.UTF_8)));
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
        apply(p);
        save();
        return true;
    }

    private static int index(Properties p, String key, int fallback, int size) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key, String.valueOf(fallback))), size);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
