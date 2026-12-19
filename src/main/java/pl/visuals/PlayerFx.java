package pl.visuals;

import static pl.visuals.Config.Option.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Wyglad wlasnej postaci. Chams, Outline i Silhouette uzywaja obrysu (glow) z kolorem z ustawien,
 * reszta to czasteczki i nakladki. Wszystko widoczne tylko u Ciebie.
 */
public final class PlayerFx {
    private static Object lastPlayer;
    private static long spawnStart;
    private static boolean wasDead;
    private static int ticks;

    private PlayerFx() {}

    /** Kolor obrysu postaci albo -1, gdy zaden tryb nie jest wlaczony. */
    public static int glowColor() {
        long now = System.currentTimeMillis();
        if (CHAMS.on) {
            float pulse = 0.65f + 0.35f * (float) Math.sin(now / 350.0);
            return Draw.mix(0x000000, Fx.color(CHAMS, 0f), pulse);
        }
        if (SILHOUETTE.on) return Fx.color(SILHOUETTE, (now % 2400) / 2400f);
        if (PLAYEROUTLINE.on) return Fx.color(PLAYEROUTLINE, 0.5f);
        if (Config.Option.OUTLINE.on) return Mth.hsvToRgb((now % 3000) / 3000f, 0.8f, 1f);
        return -1;
    }

    public static boolean glowing() {
        return CHAMS.on || SILHOUETTE.on || PLAYEROUTLINE.on || Config.Option.OUTLINE.on;
    }

    private static double rnd() {
        return Math.random() - 0.5;
    }

    static void tick(Minecraft mc) {
        ticks++;
        Player p = mc.player;
        long now = System.currentTimeMillis();
        // Nowy obiekt gracza = wejscie do swiata albo odrodzenie
        if (p != lastPlayer) {
            lastPlayer = p;
            spawnStart = now;
            wasDead = false;
        }
        boolean third = !mc.options.getCameraType().isFirstPerson();
        double x = p.getX(), y = p.getY(), z = p.getZ();

        if (SPAWNANIM.on && now - spawnStart < 1600) spawn(mc, x, y, z, (now - spawnStart) / 1600f);

        boolean dead = p.isDeadOrDying() || p.getHealth() <= 0f;
        if (DISSOLVE.on && dead && !wasDead) dissolve(mc, x, y, z);
        wasDead = dead;

        if (!third) return;

        if (FAKESHADOW.on && ticks % 2 == 0) {
            DustParticleOptions dark = new DustParticleOptions(Fx.color(FAKESHADOW, 0f), 1.0f);
            for (int i = Particles.n(9 * Fx.strength(FAKESHADOW)); i > 0; i--) {
                double r = 0.6 * Math.sqrt(Math.random()), a = Math.random() * Math.PI * 2;
                mc.level.addParticle(dark, x + Math.cos(a) * r, y + 0.03, z + Math.sin(a) * r, 0, 0, 0);
            }
        }
        if (ANIMSKIN.on) animatedSkin(mc, p, x, y, z);
        if (SILHOUETTE.on && ticks % 2 == 0) {
            // Cienka powloka czasteczek w ksztalcie kapsuly, kolor zmienia sie z wysokoscia
            for (int i = Particles.n(8 * Fx.strength(SILHOUETTE)); i > 0; i--) {
                double h = Math.random() * 1.8, a = Math.random() * Math.PI * 2;
                double r = h > 1.45 ? 0.27 : 0.4;
                mc.level.addParticle(new DustParticleOptions(Fx.color(SILHOUETTE, (float) (h / 1.8)), 0.6f),
                        x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0, 0, 0);
            }
        }
    }

    // Swiecace oczy (mrugaja) i pas blasku wedrujacy po ciele
    private static void animatedSkin(Minecraft mc, Player p, double x, double y, double z) {
        double yaw = Math.toRadians(p.getYRot());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = Math.cos(yaw), rz = Math.sin(yaw);
        boolean blink = ticks % 90 < 4;
        if (!blink && ticks % 2 == 0) {
            DustParticleOptions eye = new DustParticleOptions(Fx.color(ANIMSKIN, 0f), 0.45f);
            double ey = y + p.getEyeHeight() + 0.02;
            for (int side = -1; side <= 1; side += 2) {
                mc.level.addParticle(eye, x + fx * 0.27 + rx * 0.12 * side, ey, z + fz * 0.27 + rz * 0.12 * side,
                        0, 0, 0);
            }
        }
        double h = (ticks * 0.045) % 2.0;
        DustParticleOptions band = new DustParticleOptions(Fx.color(ANIMSKIN, (float) (h / 2.0)), 0.5f);
        for (int i = Particles.n(6 * Fx.strength(ANIMSKIN)); i > 0; i--) {
            double a = Math.random() * Math.PI * 2;
            mc.level.addParticle(band, x + Math.cos(a) * 0.38, y + h, z + Math.sin(a) * 0.38, 0, 0, 0);
        }
    }

    // Pierscien zwezajacy sie ku gorze, jak materializacja
    private static void spawn(Minecraft mc, double x, double y, double z, float t) {
        double radius = 1.4 * (1 - t) + 0.25, height = t * 2.0;
        for (int i = 0; i < 6; i++) {
            double a = ticks * 0.5 + i * Math.PI / 3;
            mc.level.addParticle(new DustParticleOptions(Fx.color(SPAWNANIM, i / 6f), 1.0f),
                    x + Math.cos(a) * radius, y + height, z + Math.sin(a) * radius, 0, 0, 0);
        }
        if (t < 0.4f) {
            mc.level.addParticle(ParticleTypes.END_ROD, x + rnd() * 0.6, y + 0.1, z + rnd() * 0.6, 0, 0.1, 0);
        }
    }

    // Rozsypanie sie w pyl po smierci
    private static void dissolve(Minecraft mc, double x, double y, double z) {
        float s = Fx.strength(DISSOLVE);
        for (int i = 0, n = Particles.n(70 * s); i < n; i++) {
            mc.level.addParticle(new DustParticleOptions(Fx.color(DISSOLVE, (float) Math.random()), 1.0f),
                    x + rnd() * 0.7, y + Math.random() * 1.8, z + rnd() * 0.7, 0, 0, 0);
        }
        for (int i = 0, n = Particles.n(40 * s); i < n; i++) {
            mc.level.addParticle(ParticleTypes.ASH, x + rnd() * 0.7, y + Math.random() * 1.8, z + rnd() * 0.7,
                    rnd() * 0.15, 0.04 + Math.random() * 0.08, rnd() * 0.15);
        }
    }

    /** Blysk przy pojawieniu sie postaci. */
    static void overlay(GuiGraphics g, Minecraft mc, long now) {
        if (!SPAWNANIM.on) return;
        long age = now - spawnStart;
        if (age < 0 || age > 1200) return;
        float t = 1f - age / 1200f;
        int w = g.guiWidth(), h = g.guiHeight();
        Draw.edgeGlow(g, w, h, Fx.color(SPAWNANIM, 0.3f), Math.round(150 * t * t * Fx.strength(SPAWNANIM)),
                Math.min(w, h) / 3);
    }
}
