package pl.visuals;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public enum Option {
        KEYS("Keystrokes 2.0", true), COMBO("Combo Counter", true), HITCOLOR("Hit Color", true),
        ARMOR("Armor HUD", true), POTION("Potion HUD", true), TARGET("Target HUD", true),
        SPRINT("Toggle Sprint", false), ZOOM("Zoom (C)", true), FPS("FPS + RAM", true),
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
        TITLEANIM("Ekran tytułowy", true);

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

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skwmods.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Option o : Option.values()) o.on = Boolean.parseBoolean(p.getProperty(o.name(), String.valueOf(o.on)));
        hitColor = index(p, "hitColor", hitColor, COLORS.length);
        crosshairColor = index(p, "crosshairColor", crosshairColor, COLORS.length);
        crosshairStyle = index(p, "crosshairStyle", crosshairStyle, CROSSHAIR_NAMES.length);
        coordStyle = index(p, "coordStyle", coordStyle, COORD_NAMES.length);
    }

    private static int index(Properties p, String key, int fallback, int size) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key, String.valueOf(fallback))), size);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Option o : Option.values()) p.setProperty(o.name(), String.valueOf(o.on));
        p.setProperty("hitColor", String.valueOf(hitColor));
        p.setProperty("crosshairColor", String.valueOf(crosshairColor));
        p.setProperty("crosshairStyle", String.valueOf(crosshairStyle));
        p.setProperty("coordStyle", String.valueOf(coordStyle));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "SKW MODS");
        } catch (IOException e) {
            System.err.println("[SKW MODS] Nie zapisano ustawien: " + e.getMessage());
        }
    }
}
