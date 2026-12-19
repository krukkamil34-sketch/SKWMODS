package pl.visuals;

import static pl.visuals.Config.Option.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Efekty swiata: bable, poswiata lawy, cząsteczki otoczenia, podswietlenie bloku, granice chunkow
 * oraz nakladki ekranowe (mgla, promienie slonca, niebo Netheru i Endu).
 * Prawdziwa mgla i niebo siedza w shaderach, ktore roznia sie miedzy wersjami, wiec sa to nakladki.
 */
final class WorldFx {
    private static int ticks;
    private static float lava, sun;

    private WorldFx() {}

    static String dimension(Minecraft mc) {
        String id = String.valueOf(mc.level.dimension());
        return id.contains("the_nether") ? "nether" : id.contains("the_end") ? "end" : "overworld";
    }

    private static double rnd() {
        return Math.random() - 0.5;
    }

    static void tick(Minecraft mc) {
        ticks++;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();

        if (BUBBLES.on && mc.player.isUnderWater()) {
            for (int i = Particles.n(2 * Fx.strength(BUBBLES)); i > 0; i--) {
                mc.level.addParticle(ParticleTypes.BUBBLE, x + rnd() * 1.2, y + 0.5 + Math.random() * 1.5,
                        z + rnd() * 1.2, 0, 0.08 + Math.random() * 0.05, 0);
            }
        }

        lavaScan(mc, x, y, z);

        if (AMBIENT.on && ticks % 3 == 0) ambient(mc, x, y, z);

        if (BLOCKHL.on && ticks % 2 == 0 && mc.screen == null && mc.hitResult instanceof BlockHitResult hit
                && !mc.level.getBlockState(hit.getBlockPos()).isAir()) {
            highlight(mc, hit);
        }

        if (CHUNKS.on && Fx.mode(CHUNKS) == 0 && ticks % 8 == 0) chunkBorders(mc, x, y, z);
    }

    // Losowe probkowanie zamiast skanowania calej okolicy; wygladzanie zalatuje dziury w probkach
    private static void lavaScan(Minecraft mc, double x, double y, double z) {
        float target = 0f;
        if (LAVAGLOW.on) {
            BlockPos base = mc.player.blockPosition();
            double best = 99;
            for (int i = 0; i < 56; i++) {
                BlockPos pos = base.offset((int) (Math.random() * 17) - 8, (int) (Math.random() * 9) - 4,
                        (int) (Math.random() * 17) - 8);
                if (!mc.level.getBlockState(pos).is(Blocks.LAVA)) continue;
                double dx = pos.getX() + 0.5 - x, dy = pos.getY() + 0.5 - (y + 1), dz = pos.getZ() + 0.5 - z;
                best = Math.min(best, Math.sqrt(dx * dx + dy * dy + dz * dz));
                if (ticks % 3 == 0 && mc.level.getBlockState(pos.above()).isAir()) {
                    mc.level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + Math.random(), pos.getY() + 1.05,
                            pos.getZ() + Math.random(), 0, 0.03, 0);
                }
            }
            if (best < 99) target = (float) Math.max(0, 1 - best / 9.0);
        }
        // Szybko rosnie przy zblizaniu sie do lawy, wolno gasnie
        lava += (target - lava) * (target > lava ? 0.25f : 0.05f);
    }

    private static void ambient(Minecraft mc, double x, double y, double z) {
        int mode = Fx.mode(AMBIENT);
        if (mode == 0) {
            mode = switch (dimension(mc)) {
                case "nether" -> 2;
                case "end" -> 3;
                default -> 1;
            };
        }
        for (int i = Particles.n(3 * Fx.strength(AMBIENT)); i > 0; i--) {
            double px = x + rnd() * 26, py = y + rnd() * 10 + 1.5, pz = z + rnd() * 26;
            ParticleOptions type = switch (mode) {
                case 2 -> ParticleTypes.ASH;
                case 3 -> ParticleTypes.END_ROD;
                case 4 -> ParticleTypes.SNOWFLAKE;
                default -> new DustParticleOptions(Fx.color(AMBIENT, (float) Math.random()), 0.35f);
            };
            mc.level.addParticle(type, px, py, pz, rnd() * 0.01, rnd() * 0.01 - 0.003, rnd() * 0.01);
        }
    }

    private static void highlight(Minecraft mc, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        DustParticleOptions dust = new DustParticleOptions(Fx.color(BLOCKHL, (ticks % 60) / 60f), 0.55f);
        for (double t = 0; t <= 1; t += 0.5) {
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    mc.level.addParticle(dust, pos.getX() + t, pos.getY() + a, pos.getZ() + b, 0, 0, 0);
                    mc.level.addParticle(dust, pos.getX() + a, pos.getY() + t, pos.getZ() + b, 0, 0, 0);
                    mc.level.addParticle(dust, pos.getX() + a, pos.getY() + b, pos.getZ() + t, 0, 0, 0);
                }
            }
        }
        // Zaznaczona sciana bloku
        Direction face = hit.getDirection();
        for (int i = Particles.n(3 * Fx.strength(BLOCKHL)); i > 0; i--) {
            double fx = face.getStepX() != 0 ? (face.getStepX() > 0 ? 1.03 : -0.03) : Math.random();
            double fy = face.getStepY() != 0 ? (face.getStepY() > 0 ? 1.03 : -0.03) : Math.random();
            double fz = face.getStepZ() != 0 ? (face.getStepZ() > 0 ? 1.03 : -0.03) : Math.random();
            mc.level.addParticle(dust, pos.getX() + fx, pos.getY() + fy, pos.getZ() + fz, 0, 0, 0);
        }
    }

    private static void chunkBorders(Minecraft mc, double x, double y, double z) {
        int cx = ((int) Math.floor(x) >> 4) << 4, cz = ((int) Math.floor(z) >> 4) << 4;
        DustParticleOptions edge = new DustParticleOptions(Fx.color(CHUNKS, 0.5f), 0.8f);
        DustParticleOptions corner = new DustParticleOptions(0xFFDD33, 1.0f);
        double[] heights = {y + 0.1, y + 1.1, y + 2.1};
        for (int t = 0; t <= 16; t += 2) {
            for (double hy : heights) {
                mc.level.addParticle(edge, cx + t, hy, cz, 0, 0, 0);
                mc.level.addParticle(edge, cx + t, hy, cz + 16, 0, 0, 0);
                mc.level.addParticle(edge, cx, hy, cz + t, 0, 0, 0);
                mc.level.addParticle(edge, cx + 16, hy, cz + t, 0, 0, 0);
            }
        }
        // Pionowe slupy w rogach
        for (int k = -4; k <= 5; k++) {
            mc.level.addParticle(corner, cx, y + k, cz, 0, 0, 0);
            mc.level.addParticle(corner, cx + 16, y + k, cz, 0, 0, 0);
            mc.level.addParticle(corner, cx, y + k, cz + 16, 0, 0, 0);
            mc.level.addParticle(corner, cx + 16, y + k, cz + 16, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ nakladki ekranu

    static void overlay(GuiGraphics g, Minecraft mc, long now) {
        int w = g.guiWidth(), h = g.guiHeight();

        if (COLORFOG.on) {
            float s = Fx.strength(COLORFOG);
            // Gestsza przy ziemi niz przy niebie
            Draw.vfade(g, 0, 0, w, h, Fx.color(COLORFOG, 0.5f), Math.round(14 * s), Math.round(54 * s));
        }
        if (NETHERSKY.on && dimension(mc).equals("nether")) sky(g, mc, w, h, now, NETHERSKY, false);
        if (ENDSKY.on && dimension(mc).equals("end")) sky(g, mc, w, h, now, ENDSKY, true);

        sunRays(g, mc, w, h, now);

        if (lava > 0.02f) {
            float s = Fx.strength(LAVAGLOW);
            float flicker = 0.85f + 0.15f * (float) Math.sin(now / 90.0);
            int rgb = Fx.color(LAVAGLOW, 0.5f);
            g.fill(0, 0, w, h, Draw.argb(Math.round(24 * lava * s), rgb));
            Draw.edgeGlow(g, w, h, rgb, Math.min(230, Math.round(140 * lava * s * flicker)), Math.min(w, h) / 3);
        }
    }

    // Gorna czesc ekranu: gradient plus falujace pasy (zorza) i, w Endzie, migoczace gwiazdy
    private static void sky(GuiGraphics g, Minecraft mc, int w, int h, long now, Config.Option o, boolean stars) {
        float s = Fx.strength(o);
        int top = Fx.color(o, 0f), wave = Fx.color(o, 0.7f);
        // Im wyzej patrzysz, tym wyrazniej widac niebo
        float look = Mth.clamp((25f - mc.player.getXRot()) / 70f, 0.3f, 1f);
        Draw.vfade(g, 0, 0, w, Math.round(h * 0.62f), top, Math.min(200, Math.round(96 * s * look)), 0);
        for (int i = 0; i < 3; i++) {
            int y = Math.round(h * (0.08f + i * 0.1f) + (float) Math.sin(now / 1700.0 + i * 1.7) * h * 0.03f);
            Draw.band(g, 0, y, w, Math.round(h * 0.08f), wave, Math.min(120, Math.round(46 * s * look)));
        }
        if (!stars) return;
        for (int i = 0; i < 52; i++) {
            int sx = (i * 977 + 131) % 1000 * w / 1000, sy = (i * 613 + 57) % 1000 * (h * 6 / 10) / 1000;
            float twinkle = 0.5f + 0.5f * (float) Math.sin(now / (180.0 + i * 11) + i);
            int size = i % 5 == 0 ? 2 : 1;
            g.fill(sx, sy, sx + size, sy + size, Draw.argb(Math.round(230 * twinkle * look), 0xFFFFFF));
        }
    }

    private static void sunRays(GuiGraphics g, Minecraft mc, int w, int h, long now) {
        float target = 0f;
        if (SUNRAYS.on && dimension(mc).equals("overworld")) {
            long tod = mc.level.getDayTime() % 24000;
            boolean day = tod < 12300;
            boolean open = mc.level.canSeeSky(mc.player.blockPosition().above());
            if (day && open && !mc.level.isRaining()) {
                // Najmocniejsze w poludnie, ale rano i wieczorem tez widac
                target = 0.45f + 0.55f * (float) Math.max(0, Math.sin(Math.PI * tod / 12000.0));
            }
        }
        sun += (target - sun) * 0.03f;
        if (sun < 0.02f) return;

        float s = Fx.strength(SUNRAYS);
        int rgb = Fx.color(SUNRAYS, 0.5f);
        float look = Mth.clamp((35f - mc.player.getXRot()) / 60f, 0.15f, 1f);
        for (int i = 0; i < 7; i++) {
            float base = w * (0.04f + 0.16f * i) + (float) Math.sin(now / 2600.0 + i * 1.9) * 14f;
            float width = 10f + 16f * (0.5f + 0.5f * (float) Math.sin(now / 3100.0 + i * 2.3));
            float pulse = 0.6f + 0.4f * (float) Math.sin(now / 1900.0 + i);
            int top = Math.round(46 * s * sun * look * pulse);
            for (int y = 0; y < h; y += 4) {
                float t = y / (float) h;
                int a = Math.round(top * (1 - t) * (1 - t));
                if (a <= 0) continue;
                // Promien biegnie ukosnie w dol i rozszerza sie
                int x0 = Math.round(base - y * 0.45f);
                g.fill(x0, y, x0 + Math.round(width * (0.6f + t * 0.9f)), y + 4, Draw.argb(a, rgb));
            }
        }
    }
}
