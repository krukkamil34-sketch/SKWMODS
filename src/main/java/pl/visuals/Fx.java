package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;

/**
 * Wspolne dla nowych funkcji: palety, ustawienia (sila, kolor, tryb) i filtry calego ekranu.
 * Filtry sa nakladkami GUI (bez shaderow), wiec dzialaja tak samo w kazdej wersji 1.21.x.
 */
final class Fx {
    static final String[] COLOR_NAMES = {"Motyw", "Tęcza", "Biały", "Czerwony", "Pomarańczowy", "Żółty", "Zielony",
            "Błękitny", "Niebieski", "Fioletowy", "Różowy", "Czarny"};
    // 0 = kolor motywu, 1 = tecza (liczone na biezaco)
    private static final int[] COLORS = {0, 0, 0xFFFFFF, 0xFF4455, 0xFF9922, 0xFFE74C, 0x44E070, 0x44DDEE, 0x4488FF,
            0xA066FF, 0xFF66CC, 0x000000};

    /** Nazwy trybow dla funkcji, ktore je maja (menu pokazuje wiersz "Tryb"). */
    static final Map<Config.Option, String[]> MODES = new EnumMap<>(Config.Option.class);
    /** Funkcje, ktore maja wiersze Siła / Kolor w menu. */
    static final Set<Config.Option> FX = EnumSet.of(CHAMS, PLAYEROUTLINE, FAKESHADOW, MIRROR, SILHOUETTE, ANIMSKIN,
            DISSOLVE, SPAWNANIM, COLORFOG, SUNRAYS, BUBBLES, LAVAGLOW, NETHERSKY, ENDSKY, AMBIENT, BLOCKHL,
            SMOOTHINV, SMOOTHHOTBAR, MENUTRANS, BTNANIM, SMOOTHHP, SMOOTHBOSS, CHATANIM, ENCHCOLOR, RARITYBORDER,
            NAMEBG, TOOLTIP, TOOLTIPANIM, DURABAR, MAPFRAME, BOOKGUI, CHUNKS, RETRO, PIXELFILTER, VIGNETTE,
            COLORBLIND, CRT, NVTINT, SCREENBORDER, CINEMATIC);
    /** Tych funkcji kolor nie dotyczy. */
    private static final Set<Config.Option> NO_COLOR = EnumSet.of(SMOOTHINV, MENUTRANS, BUBBLES, ENCHCOLOR,
            RARITYBORDER, DURABAR, COLORBLIND, PIXELFILTER, CINEMATIC, SMOOTHBOSS);
    /** Filtry calego ekranu: nie wchodza do presetu "Wszystko". */
    static final Set<Config.Option> SCREEN_FILTERS = EnumSet.of(RETRO, PIXELFILTER, VIGNETTE, COLORBLIND, CRT,
            NVTINT, SCREENBORDER, CINEMATIC, COLORFOG, DISSOLVE);

    static {
        MODES.put(AMBIENT, new String[]{"Auto (wymiar)", "Pyłki", "Popiół", "Gwiezdny pył", "Śnieg"});
        MODES.put(DURABAR, new String[]{"Zielony → czerwony", "Kolor motywu", "Niebieski → fiolet", "Tęcza"});
        MODES.put(CHUNKS, new String[]{"Tekst + granice", "Tylko tekst"});
        MODES.put(RETRO, new String[]{"Zielony monitor", "Sepia", "Game Boy", "Bursztyn"});
        MODES.put(COLORBLIND, new String[]{"Protanopia", "Deuteranopia", "Tritanopia"});
        MODES.put(SCREENBORDER, new String[]{"Tylko tryb F8", "Zawsze"});
        MODES.put(CINEMATIC, new String[]{"21:9", "2.35:1", "2.76:1", "1.85:1"});
        MODES.put(NVTINT, new String[]{"Tylko noktowizja", "Zawsze"});
    }

    private static final float[] ASPECTS = {21f / 9f, 2.35f, 2.76f, 1.85f};
    private static final int[] RETRO_TINT = {0x33FF66, 0xB07A3A, 0x9BBC0F, 0xFFB000};

    private static float cinema;
    private static long lastFrame;

    private Fx() {}

    static boolean hasColor(Config.Option o) {
        return FX.contains(o) && !NO_COLOR.contains(o);
    }

    static int defaultColor(Config.Option o) {
        return switch (o) {
            case FAKESHADOW, VIGNETTE -> 11;
            case LAVAGLOW -> 4;
            case SUNRAYS -> 5;
            case COLORFOG -> 7;
            case NETHERSKY -> 3;
            case ENDSKY -> 9;
            case NVTINT -> 6;
            case SCREENBORDER -> 2;
            case BOOKGUI -> 4;
            case SMOOTHHP -> 2;
            default -> 0;
        };
    }

    /** Kolor funkcji: motyw (zalezny od offsetu 0..1), tecza albo stala z palety. */
    static int color(Config.Option o, float offset) {
        int index = Math.max(0, Math.min(COLORS.length - 1, Config.get("c." + o.name())));
        if (index == 0) return Draw.accent(offset);
        if (index == 1) return Mth.hsvToRgb(Mth.frac((System.currentTimeMillis() % 3000) / 3000f + offset), 0.8f, 1f);
        return COLORS[index];
    }

    static float strength(Config.Option o) {
        return Config.get("i." + o.name()) / 100f;
    }

    static int mode(Config.Option o) {
        String[] names = MODES.get(o);
        int max = names == null ? 0 : names.length - 1;
        return Math.max(0, Math.min(max, Config.get("m." + o.name())));
    }

    /** Pary kolorow akcentu bezpieczne dla daltonistow (paleta Okabe-Ito). */
    static int[] safePalette() {
        return switch (mode(COLORBLIND)) {
            case 2 -> new int[]{0xD55E00, 0x56B4E9};
            default -> new int[]{0x0072B2, 0xE69F00};
        };
    }

    // ------------------------------------------------------------------ warstwy

    /** Pod elementami HUD: efekty swiata i postaci rysowane na ekranie. */
    static void under(GuiGraphics g, Minecraft mc, long now) {
        WorldFx.overlay(g, mc, now);
        PlayerFx.overlay(g, mc, now);
        if (NVTINT.on) nightVision(g, mc);
    }

    /** Nad HUD: filtry calego ekranu. */
    static void over(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();
        if (RETRO.on) retro(g, w, h);
        if (PIXELFILTER.on) pixel(g, w, h);
        if (CRT.on) crt(g, w, h, now);
        if (VIGNETTE.on) vignette(g, w, h);
        cinematic(g, w, h, now);
        if (SCREENBORDER.on && Config.get("m." + SCREENBORDER.name()) == 1) border(g, w, h, now);
    }

    /** Tryb screenshota (F8): HUD ukryty, ale ramka i pasy zostaja. */
    static void photo(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();
        cinematic(g, w, h, now);
        if (SCREENBORDER.on) border(g, w, h, now);
    }

    private static void nightVision(GuiGraphics g, Minecraft mc) {
        boolean active = mc.player != null && mc.player.getEffect(MobEffects.NIGHT_VISION) != null;
        if (!active && mode(NVTINT) == 0) return;
        int alpha = Math.round(34 * strength(NVTINT));
        g.fill(0, 0, g.guiWidth(), g.guiHeight(), Draw.argb(alpha, color(NVTINT, 0.5f)));
    }

    private static void vignette(GuiGraphics g, int w, int h) {
        float s = strength(VIGNETTE);
        int rgb = color(VIGNETTE, 0.5f);
        int size = Math.round(Math.min(w, h) * 0.34f);
        Draw.edgeGlow(g, w, h, rgb, Math.min(230, Math.round(120 * s)), size);
        // Rogi ciemniejsze niz krawedzie, jak w prawdziwej winiecie
        Draw.corners(g, w, h, Math.round(size * 0.95f), 6, Draw.argb(Math.min(60, Math.round(9 * s)), rgb));
    }

    private static void crt(GuiGraphics g, int w, int h, long now) {
        float s = strength(CRT);
        int line = Draw.argb(Math.min(160, Math.round(46 * s)), 0);
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, line);
        // Jasny pas przesuwajacy sie w dol, jak odswiezanie lampy
        int bandY = (int) (now / 14 % (h + 60)) - 60;
        Draw.band(g, 0, bandY, w, 60, 0xFFFFFF, Math.min(60, Math.round(16 * s)));
        // Rozjazd barw na bokach
        g.fill(0, 0, 2, h, Draw.argb(Math.round(26 * s), 0xFF0000));
        g.fill(w - 2, 0, w, h, Draw.argb(Math.round(26 * s), 0x00FFFF));
        if ((now / 70) % 11 == 0) g.fill(0, 0, w, h, Draw.argb(Math.round(7 * s), 0xFFFFFF));
        Draw.edgeGlow(g, w, h, 0, Math.min(200, Math.round(70 * s)), Math.round(Math.min(w, h) * 0.2f));
    }

    private static void retro(GuiGraphics g, int w, int h) {
        float s = strength(RETRO);
        int tint = RETRO_TINT[mode(RETRO)];
        g.fill(0, 0, w, h, Draw.argb(Math.min(110, Math.round(44 * s)), tint));
        int dark = Draw.argb(Math.min(120, Math.round(30 * s)), 0);
        for (int y = 0; y < h; y += 2) g.fill(0, y, w, y + 1, dark);
        Draw.edgeGlow(g, w, h, 0, Math.min(200, Math.round(80 * s)), Math.round(Math.min(w, h) * 0.18f));
    }

    private static void pixel(GuiGraphics g, int w, int h) {
        // Siatka komorek: im wieksza sila, tym grubsze "piksele"
        int cell = Math.max(2, Math.round(2 + strength(PIXELFILTER) * 2));
        int color = Draw.argb(54, 0);
        for (int x = 0; x < w; x += cell) g.fill(x, 0, x + 1, h, color);
        for (int y = 0; y < h; y += cell) g.fill(0, y, w, y + 1, color);
    }

    private static void cinematic(GuiGraphics g, int w, int h, long now) {
        float dt = Math.min(100, now - lastFrame);
        lastFrame = now;
        cinema += ((CINEMATIC.on ? 1f : 0f) - cinema) * Math.min(1f, dt / 140f);
        if (cinema < 0.01f) return;
        float aspect = ASPECTS[mode(CINEMATIC)];
        int bar = Math.max(0, Math.round((h - w / aspect) / 2f * cinema));
        if (bar <= 0) return;
        g.fill(0, 0, w, bar, 0xFF000000);
        g.fill(0, h - bar, w, h, 0xFF000000);
    }

    private static void border(GuiGraphics g, int w, int h, long now) {
        float s = strength(SCREENBORDER);
        int t = Math.max(2, Math.round(3 * s));
        int a = Draw.argb(255, color(SCREENBORDER, 0f)), b = Draw.argb(255, color(SCREENBORDER, 1f));
        int step = 4;
        for (int x = 0; x < w; x += step) {
            int c = Draw.argb(255, color(SCREENBORDER, x / (float) w));
            g.fill(x, 0, x + step, t, c);
            g.fill(x, h - t, x + step, h, c);
        }
        g.fill(0, t, t, h - t, a);
        g.fill(w - t, t, w, h - t, b);
        // Cienka linia w srodku i narozniki
        Draw.frame(g, t + 3, t + 3, w - 2 * t - 6, h - 2 * t - 6, 1, Draw.argb(130, 0xFFFFFF));
        int c = 14 + t;
        int white = 0xFFFFFFFF;
        g.fill(t + 3, t + 3, t + 3 + c, t + 5, white);
        g.fill(t + 3, t + 3, t + 5, t + 3 + c, white);
        g.fill(w - t - 3 - c, t + 3, w - t - 3, t + 5, white);
        g.fill(w - t - 5, t + 3, w - t - 3, t + 3 + c, white);
        g.fill(t + 3, h - t - 5, t + 3 + c, h - t - 3, white);
        g.fill(t + 3, h - t - 3 - c, t + 5, h - t - 3, white);
        g.fill(w - t - 3 - c, h - t - 5, w - t - 3, h - t - 3, white);
        g.fill(w - t - 5, h - t - 3 - c, w - t - 3, h - t - 3, white);
    }
}
