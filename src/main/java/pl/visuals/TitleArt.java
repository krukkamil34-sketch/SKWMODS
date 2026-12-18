package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;

/** Tlo i napis SKW MODS na ekranie tytulowym. */
final class TitleArt {
    static final int IMAGE_W = 870, IMAGE_H = 532;

    static void background(GuiGraphics g) {
        int w = g.guiWidth(), h = g.guiHeight();
        // "Cover": obraz wypelnia caly ekran, nadmiar jest przyciety
        float scale = Math.max(w / (float) IMAGE_W, h / (float) IMAGE_H);
        Gfx.push(g, (w - IMAGE_W * scale) / 2f, (h - IMAGE_H * scale) / 2f, scale);
        Gfx.image(g, IMAGE_W, IMAGE_H);
        Gfx.pop(g);
        g.fill(0, 0, w, h, 0x30000000);
    }

    private static final String[][] FONT = {
            {".####", "#....", "#....", ".###.", "....#", "....#", "####."},
            {"#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"},
            {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"},
            {"#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"},
            {".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."},
            {"####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."},
    };
    // S K W [spacja] M O D
    private static final int[] LETTERS = {0, 1, 2, -1, 3, 4, 5};
    private static final int CELL = 8;

    /** Klockowe litery jak w logo Minecrafta: kamienna faktura, fazy i czarny obrys. */
    static void title(GuiGraphics g) {
        int total = 0;
        for (int letter : LETTERS) total += letter < 0 ? 3 : 6;
        total--;
        int w = g.guiWidth();
        float cell = Math.max(2f, Math.min(7f, w * 0.62f / total));
        float scale = cell / CELL;
        Gfx.push(g, (w - total * cell) / 2f, 22, scale);
        // Cien, obrys, potem wypelnienie
        for (int pass = 0; pass < 3; pass++) {
            int col = 0;
            for (int letter : LETTERS) {
                if (letter < 0) {
                    col += 3;
                    continue;
                }
                String[] rows = FONT[letter];
                for (int y = 0; y < rows.length; y++) {
                    for (int x = 0; x < 5; x++) {
                        if (rows[y].charAt(x) != '#') continue;
                        int cx = (col + x) * CELL, cy = y * CELL;
                        if (pass == 0) {
                            g.fill(cx + 3, cy + 5, cx + CELL + 5, cy + CELL + 7, 0x70000000);
                        } else if (pass == 1) {
                            g.fill(cx - 2, cy - 2, cx + CELL + 2, cy + CELL + 2, 0xFF0A0A14);
                        } else {
                            block(g, cx, cy, col + x, y);
                        }
                    }
                }
                col += 6;
            }
        }
        Gfx.pop(g);
    }

    private static void block(GuiGraphics g, int x, int y, int gx, int gy) {
        int hash = (gx * 73856093) ^ (gy * 19349663);
        int noise = ((hash >> 3) & 15) - 8;
        int r = clamp(0x4F + noise), gr = clamp(0x86 + noise), b = clamp(0xD8 + noise);
        g.fill(x, y, x + CELL, y + CELL, 0xFF000000 | (r << 16) | (gr << 8) | b);
        g.fill(x, y, x + CELL, y + 1, 0xFF000000 | (clamp(r + 40) << 16) | (clamp(gr + 40) << 8) | clamp(b + 30));
        g.fill(x, y, x + 1, y + CELL, 0xFF000000 | (clamp(r + 28) << 16) | (clamp(gr + 28) << 8) | clamp(b + 20));
        g.fill(x, y + CELL - 2, x + CELL, y + CELL, 0xFF000000 | (clamp(r - 45) << 16) | (clamp(gr - 45) << 8) | clamp(b - 40));
        g.fill(x + CELL - 1, y, x + CELL, y + CELL, 0xFF000000 | (clamp(r - 30) << 16) | (clamp(gr - 30) << 8) | clamp(b - 25));
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
