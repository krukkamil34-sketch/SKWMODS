package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/** Wlasny kursor: ksztalty jako maski pikseli, rysowane wszedzie tam, gdzie jest kursor. */
final class CursorArt {
    static final String[] SHAPES = {"Strzałka", "Krzyżyk", "Pierścień", "Kropka", "Diament"};
    static final String[] COLOR_NAMES = {"Biały", "Motyw", "Tęcza", "Niebieski", "Czerwony", "Zielony", "Różowy", "Żółty"};
    private static final int[] COLORS = {0xFFFFFF, -1, -1, 0x3B9BFF, 0xFF4455, 0x44FF88, 0xFF66CC, 0xFFDD33};

    private static final String[][] MASKS = {
            {"X.......", "XX......", "XXX.....", "XXXX....", "XXXXX...", "XXXXXX..", "XXXXXXX.", "XXXXXXXX",
                    "XXXXX...", "XX.XX...", "X..XX...", "...XX...", "....XX..", "....XX.."},
            {"....X....", "....X....", "....X....", "....X....", "XXXXXXXXX", "....X....", "....X....", "....X....",
                    "....X...."},
            {"..XXXXX..", ".X.....X.", "X.......X", "X.......X", "X.......X", "X.......X", "X.......X", ".X.....X.",
                    "..XXXXX.."},
            {".XXX.", "XXXXX", "XXXXX", "XXXXX", ".XXX."},
            {"....X....", "...XXX...", "..XXXXX..", ".XXXXXXX.", "XXXXXXXXX", ".XXXXXXX.", "..XXXXX..", "...XXX...",
                    "....X...."},
    };
    // Punkt, ktory wskazuje myszka
    private static final int[][] HOTSPOT = {{0, 0}, {4, 4}, {4, 4}, {2, 2}, {4, 4}};

    static int color() {
        int index = Config.get("ccolor");
        if (index == 1) return Draw.accent(0.5f);
        if (index == 2) return Mth.hsvToRgb((System.currentTimeMillis() % 2000) / 2000f, 0.8f, 1f);
        return COLORS[index];
    }

    static void draw(GuiGraphics g, int mx, int my) {
        int shape = Config.get("cshape");
        float scale = Config.get("csize") / 100f * 1.2f;
        String[] mask = MASKS[shape];
        Gfx.push(g, mx - HOTSPOT[shape][0] * scale, my - HOTSPOT[shape][1] * scale, scale);
        if (Config.get("coutline") == 1) {
            for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, 1}, {-1, 1}, {1, -1}}) {
                fill(g, mask, d[0], d[1], 0xFF000000);
            }
        }
        fill(g, mask, 0, 0, 0xFF000000 | color());
        Gfx.pop(g);
    }

    private static void fill(GuiGraphics g, String[] mask, int ox, int oy, int color) {
        for (int y = 0; y < mask.length; y++) {
            String row = mask[y];
            for (int x = 0; x < row.length(); x++) {
                if (row.charAt(x) != 'X') continue;
                int end = x;
                while (end < row.length() && row.charAt(end) == 'X') end++;
                g.fill(x + ox, y + oy, end + ox, y + 1 + oy, color);
                x = end;
            }
        }
    }
}
