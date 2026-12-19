package pl.visuals;

import net.minecraft.client.gui.GuiGraphics;

/** Tlo i napis SKW MODS na ekranie tytulowym. */
final class TitleArt {
    static final int IMAGE_W = 870, IMAGE_H = 532;

    static void background(GuiGraphics g) {
        int w = g.guiWidth(), h = g.guiHeight();
        double t = System.currentTimeMillis() / 1000.0;
        // "Cover" z zapasem na obrot, zeby w rogach nie bylo widac krawedzi obrazu
        float cover = Math.max(w / (float) IMAGE_W, h / (float) IMAGE_H);
        float scale = cover * (1.22f + 0.05f * (float) Math.sin(t / 6.0));
        Gfx.push(g, w / 2f + (float) Math.sin(t / 7.0) * 8f, h / 2f + (float) Math.cos(t / 9.0) * 5f, scale);
        Gfx.rotate(g, (float) Math.sin(t / 8.0) * 2.5f);
        Gfx.push(g, -IMAGE_W / 2f, -IMAGE_H / 2f, 1f);
        Gfx.image(g, IMAGE_W, IMAGE_H);
        Gfx.pop(g);
        Gfx.pop(g);
        // Fioletowy odcien i przyciemnienie dolu, jak w tle z wzoru
        g.fill(0, 0, w, h, 0x2A2A0A55);
        g.fillGradient(0, h / 2, w, h, 0x00000000, 0x66000010);
    }

    private static final String[][] FONT = {
            {".####", "#....", "#....", ".###.", "....#", "....#", "####."},
            {"#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"},
            {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"},
            {"#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"},
            {".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."},
            {"####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."},
    };
    // S K W M O D S
    private static final int[] LETTERS = {0, 1, 2, 3, 4, 5, 0};
    private static final int CELL = 8;

    /** Klockowe litery jak w logo Minecrafta, fioletowe; kolysze sie, a co kilka sekund robi pelny obrot. */
    static void title(GuiGraphics g) {
        int total = LETTERS.length * 6 - 1;
        int w = g.guiWidth();
        float cell = Math.max(2f, Math.min(6f, w * 0.5f / total));
        double t = System.currentTimeMillis() / 1000.0;
        // Co 7 sekund jeden pelny obrot wokol osi pionowej (splaszczenie szerokosci)
        double phase = (t % 7.0) / 7.0;
        float flip = phase < 0.22 ? (float) Math.cos(phase / 0.22 * Math.PI * 2) : 1f;
        if (Math.abs(flip) < 0.04f) flip = flip < 0 ? -0.04f : 0.04f;
        float bob = (float) Math.sin(t * 1.6) * 3f, tilt = (float) Math.sin(t * 0.9) * 2.5f;

        Gfx.push(g, w / 2f, 20 + 3.5f * cell + bob, cell / CELL);
        Gfx.rotate(g, tilt);
        Gfx.scale(g, flip, 1f);
        int ox = -total * CELL / 2, oy = -7 * CELL / 2;
        // Cien, obrys, potem wypelnienie
        for (int pass = 0; pass < 3; pass++) {
            int col = 0;
            for (int letter : LETTERS) {
                String[] rows = FONT[letter];
                for (int y = 0; y < rows.length; y++) {
                    for (int x = 0; x < 5; x++) {
                        if (rows[y].charAt(x) != '#') continue;
                        int cx = ox + (col + x) * CELL, cy = oy + y * CELL;
                        if (pass == 0) {
                            g.fill(cx + 3, cy + 6, cx + CELL + 6, cy + CELL + 8, 0x80200040);
                        } else if (pass == 1) {
                            g.fill(cx - 2, cy - 2, cx + CELL + 2, cy + CELL + 2, 0xFF12052A);
                        } else {
                            block(g, cx, cy, col + x, y, 0x923CF2);
                        }
                    }
                }
                col += 6;
            }
        }
        Gfx.pop(g);
    }

    /** Maly napis SKWMODS (do naglowka menu), kolor wg motywu. */
    static void logo(GuiGraphics g, int x, int y, float cell, int base) {
        Gfx.push(g, x, y, cell / CELL);
        for (int pass = 1; pass < 3; pass++) {
            int col = 0;
            for (int letter : LETTERS) {
                String[] rows = FONT[letter];
                for (int ry = 0; ry < rows.length; ry++) {
                    for (int rx = 0; rx < 5; rx++) {
                        if (rows[ry].charAt(rx) != '#') continue;
                        int cx = (col + rx) * CELL, cy = ry * CELL;
                        if (pass == 1) g.fill(cx - 2, cy - 2, cx + CELL + 2, cy + CELL + 2, 0xFF0A0A14);
                        else block(g, cx, cy, col + rx, ry, base);
                    }
                }
                col += 6;
            }
        }
        Gfx.pop(g);
    }

    private static void block(GuiGraphics g, int x, int y, int gx, int gy, int base) {
        int hash = (gx * 73856093) ^ (gy * 19349663);
        int noise = ((hash >> 3) & 15) - 8;
        int r = clamp(((base >> 16) & 255) + noise), gr = clamp(((base >> 8) & 255) + noise), b = clamp((base & 255) + noise);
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
