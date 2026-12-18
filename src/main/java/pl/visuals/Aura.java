package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

/** Aury i czasteczki wokol wlasnej postaci. Widoczne tylko u Ciebie. */
final class Aura {
    private static final int[] GALAXY = {0x6633FF, 0x3399FF, 0xFF66FF, 0xFFFFFF};
    private static int t;

    private static void spawn(Minecraft mc, ParticleOptions type, double x, double y, double z,
                              double vx, double vy, double vz) {
        for (int i = Particles.n(1); i > 0; i--) mc.level.addParticle(type, x, y, z, vx, vy, vz);
    }

    private static double rnd() {
        return Math.random() - 0.5;
    }

    static void tick(Minecraft mc) {
        t++;
        Player p = mc.player;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        // W pierwszej osobie czasteczki przy kamerze zaslanialyby widok
        boolean third = !mc.options.getCameraType().isFirstPerson();
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
        double time = t * 0.12;

        if (third) {
            if (Config.Option.ORBIT.on) {
                for (int i = 0; i < 3; i++) {
                    double a = time * 1.5 + i * 2.094;
                    spawn(mc, Particles.dust(i / 3f, 1f), x + Math.cos(a) * 0.9, y + 1 + Math.sin(time + i * 2) * 0.6,
                            z + Math.sin(a) * 0.9, 0, 0, 0);
                }
            }
            if (Config.Option.HEARTAURA.on && t % 10 == 0) {
                double a = Math.random() * Math.PI * 2;
                spawn(mc, ParticleTypes.HEART, x + Math.cos(a) * 0.8, y + 0.8 + Math.random(), z + Math.sin(a) * 0.8,
                        0, 0.02, 0);
            }
            if (Config.Option.ELECTRIC.on && t % 3 == 0) {
                spawn(mc, ParticleTypes.ELECTRIC_SPARK, x + rnd() * 1.4, y + Math.random() * 1.9, z + rnd() * 1.4,
                        rnd() * 0.3, rnd() * 0.3, rnd() * 0.3);
            }
            if (Config.Option.TRAILAURA.on) {
                spawn(mc, Particles.dust((float) Math.random(), 1.1f), x + rnd() * 0.9, y + Math.random() * 1.8,
                        z + rnd() * 0.9, 0, 0, 0);
            }
            if (Config.Option.SOULFX.on && t % 4 == 0) {
                spawn(mc, ParticleTypes.SOUL, x + rnd() * 1.6, y + 0.2 + Math.random(), z + rnd() * 1.6, 0, 0.03, 0);
            }
            if (Config.Option.GALAXY.on) {
                for (int i = 0; i < 2; i++) {
                    DustParticleOptions dust = new DustParticleOptions(GALAXY[(int) (Math.random() * GALAXY.length)], 1.2f);
                    spawn(mc, dust, x + rnd() * 3, y + Math.random() * 2.4, z + rnd() * 3, 0, 0, 0);
                }
                if (t % 3 == 0) spawn(mc, ParticleTypes.PORTAL, x + rnd(), y + 1, z + rnd(), rnd(), rnd(), rnd());
            }
        }
        if (Config.Option.STARTRAIL.on && moving && t % 2 == 0) {
            spawn(mc, ParticleTypes.FIREWORK, x + rnd() * 0.3, y + 0.8, z + rnd() * 0.3, rnd() * 0.02, 0.01, rnd() * 0.02);
        }
        if (Config.Option.FOOTSTEP.on && moving && p.onGround() && t % 7 == 0) {
            double yaw = Math.toRadians(p.getYRot()), side = (t / 7) % 2 == 0 ? -1 : 1;
            spawn(mc, new DustParticleOptions(0x555555, 0.7f), x - Math.cos(yaw) * 0.15 * side, y + 0.03,
                    z - Math.sin(yaw) * 0.15 * side, 0, 0, 0);
        }
        if (Config.Option.FIREFLIES.on && t % 3 == 0) {
            spawn(mc, ParticleTypes.GLOW, x + rnd() * 24, y + rnd() * 6 + 1.5, z + rnd() * 24,
                    rnd() * 0.02, rnd() * 0.02, rnd() * 0.02);
        }
    }
}
