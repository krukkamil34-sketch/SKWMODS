package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;

/** Rysowanie dodatkowych elementow HUD: kierunek, swiatlo, wykresy i sylwetka (Mirror Player). */
final class HudExtras {
    private static final int N = 60;
    private static final float[] FPS = new float[N], MEM = new float[N];
    private static long lastSample;

    private HudExtras() {}

    private static void background(GuiGraphics g, Elements.Element e) {
        Draw.round(g, 0, 0, e.w, e.h, Config.get("radius") / 2, Draw.argb(e.alpha * 255 / 100, Config.get("background")));
    }

    // ------------------------------------------------------------------ kierunek

    static void direction(GuiGraphics g, Minecraft mc, Elements.Element e) {
        background(g, e);
        float yaw = mc.player == null ? 180f : mc.player.getYRot();
        float heading = (((yaw + 180f) % 360f) + 360f) % 360f; // 0 = N, 90 = E
        String[] points = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int i = Math.round(heading / 45f) % 8;
        Gfx.push(g, 7, 4, 2.2f);
        Draw.text(g, points[i], 0, 0, Draw.argb(255, i % 2 == 0 ? Draw.accent(0.2f) : e.textColor()));
        Gfx.pop(g);
        Draw.text(g, Math.round(heading) + "°", 42, 8, Draw.argb(255, e.textColor()));
        g.fill(5, 27, e.w - 5, 28, Draw.argb(120, e.textColor()));
        int marker = 5 + Math.round(heading / 360f * (e.w - 12));
        g.fill(marker, 24, marker + 2, 31, Draw.argb(255, Draw.accent(heading / 360f)));
    }

    // ------------------------------------------------------------------ swiatlo

    static void light(GuiGraphics g, Minecraft mc, Elements.Element e, boolean sample) {
        background(g, e);
        int block = 9, sky = 15;
        if (!sample && mc.level != null && mc.player != null) {
            BlockPos pos = mc.player.blockPosition();
            block = mc.level.getBrightness(LightLayer.BLOCK, pos);
            sky = mc.level.getBrightness(LightLayer.SKY, pos);
        }
        // Mobow wroga spawnuje sie w ciemnosci: 0 = niebezpiecznie, 1-7 = malo, 8+ = bezpiecznie
        int color = block == 0 ? 0xFF5555 : block <= 7 ? 0xFFDD55 : 0x55FF77;
        Draw.text(g, "Światło ", 4, 4, Draw.argb(255, e.textColor()));
        Draw.text(g, "B:" + block, 50, 4, Draw.argb(255, color));
        Draw.text(g, "N:" + sky, 74, 4, Draw.argb(255, 0x88CCFF));
    }

    // ------------------------------------------------------------------ wykresy

    private static void sample(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - lastSample < 100) return;
        lastSample = now;
        System.arraycopy(FPS, 1, FPS, 0, N - 1);
        System.arraycopy(MEM, 1, MEM, 0, N - 1);
        FPS[N - 1] = mc.getFps();
        Runtime rt = Runtime.getRuntime();
        MEM[N - 1] = (rt.totalMemory() - rt.freeMemory()) / (float) rt.maxMemory();
    }

    static void fpsGraph(GuiGraphics g, Minecraft mc, Elements.Element e) {
        sample(mc);
        background(g, e);
        float max = 60f, min = Float.MAX_VALUE, sum = 0;
        int count = 0;
        for (float v : FPS) {
            if (v <= 0) continue;
            max = Math.max(max, v);
            min = Math.min(min, v);
            sum += v;
            count++;
        }
        float avg = count == 0 ? 0 : sum / count;
        Draw.text(g, "FPS " + mc.getFps() + "  min " + Math.round(count == 0 ? 0 : min) + "  śr " + Math.round(avg),
                4, 2, Draw.argb(255, e.textColor()));
        for (int i = 0; i < N; i++) {
            int bar = Math.round(FPS[i] / max * 17f);
            int color = FPS[i] >= 60 ? 0xFF55FF55 : FPS[i] >= 30 ? 0xFFFFDD55 : 0xFFFF5555;
            if (bar > 0) g.fill(4 + i * 2, 28 - bar, 6 + i * 2, 28, color);
        }
    }

    static void memGraph(GuiGraphics g, Minecraft mc, Elements.Element e) {
        sample(mc);
        background(g, e);
        Runtime rt = Runtime.getRuntime();
        float used = (rt.totalMemory() - rt.freeMemory()) / 1073741824f, max = rt.maxMemory() / 1073741824f;
        Draw.text(g, String.format("RAM %.1f / %.1f GB (%d%%)", used, max, Math.round(used / max * 100f)),
                4, 2, Draw.argb(255, e.textColor()));
        for (int i = 0; i < N; i++) {
            int bar = Math.round(MEM[i] * 17f);
            int color = 0xFF000000 | Draw.mix(0x55FF55, 0xFF5555, Math.max(0f, Math.min(1f, (MEM[i] - 0.4f) / 0.5f)));
            if (bar > 0) g.fill(4 + i * 2, 28 - bar, 6 + i * 2, 28, color);
        }
    }

    // ------------------------------------------------------------------ Mirror Player

    private static void part(GuiGraphics g, int ox, int oy, int ux, int uy, int uw, int uh, int rgb, boolean mirror) {
        int x0 = ox + ux * 2, x1 = ox + (ux + uw) * 2;
        if (!mirror) {
            g.fill(x0, oy + uy * 2, x1, oy + (uy + uh) * 2, 0xFF000000 | rgb);
            return;
        }
        // Odbicie: ta sama bryla odwrocona w pionie pod linia lustra, blednaca ku dolowi
        int y0 = 64 - (uy + uh), y1 = 64 - uy;
        y0 = Math.max(y0, 32);
        y1 = Math.min(y1, 44);
        if (y1 <= y0) return;
        int alpha = Math.round(90 * (1f - (y0 - 32) / 12f));
        g.fill(x0, oy + y0 * 2, x1, oy + y1 * 2, Draw.argb(alpha, rgb));
    }

    /** Stylizowana postac odbita w lustrze; pozuje jak Ty: kuca, biegnie, dostaje obrazenia. */
    static void mirror(GuiGraphics g, Minecraft mc, Elements.Element e) {
        background(g, e);
        Player p = mc.player;
        long now = System.currentTimeMillis();
        double speed = p == null ? 0.12 : p.getDeltaMovement().horizontalDistance();
        boolean crouch = p != null && p.isCrouching(), sprint = p != null && p.isSprinting();
        boolean hurt = p != null && p.hurtTime > 0;
        float swing = (float) Math.sin(now / (sprint ? 90.0 : 140.0)) * (float) Math.min(1.0, speed * 7);
        int lift = Math.round(swing * (sprint ? 4 : 3)), dip = crouch ? 2 : 0;
        int ox = (e.w - 32) / 2, oy = 3;

        int shirt = Fx.color(Config.Option.MIRROR, 0.2f), sleeve = Fx.color(Config.Option.MIRROR, 0.6f);
        int pants = Draw.mix(Fx.color(Config.Option.MIRROR, 1f), 0x000000, 0.4f);
        int skin = 0xE8B890, hair = 0x4A3222;
        if (hurt) {
            shirt = Draw.mix(shirt, 0xFF3333, 0.6f);
            sleeve = Draw.mix(sleeve, 0xFF3333, 0.6f);
            skin = Draw.mix(skin, 0xFF3333, 0.5f);
        }
        for (int pass = 0; pass < 2; pass++) {
            boolean m = pass == 1;
            part(g, ox, oy, 4, dip, 8, 8, skin, m);
            part(g, ox, oy, 4, dip, 8, 3, hair, m);
            part(g, ox, oy, 5, 4 + dip, 2, 1, 0xFFFFFF, m);
            part(g, ox, oy, 9, 4 + dip, 2, 1, 0xFFFFFF, m);
            part(g, ox, oy, 4, 8 + dip, 8, 12 - dip, shirt, m);
            part(g, ox, oy, 0, 8 + dip - lift, 4, 12, sleeve, m);
            part(g, ox, oy, 12, 8 + dip + lift, 4, 12, sleeve, m);
            part(g, ox, oy, 0, 18 + dip - lift, 4, 2, skin, m);
            part(g, ox, oy, 12, 18 + dip + lift, 4, 2, skin, m);
            part(g, ox, oy, 4, 20, 4, 12 - Math.max(0, lift), pants, m);
            part(g, ox, oy, 8, 20, 4, 12 - Math.max(0, -lift), pants, m);
        }
    }
}
