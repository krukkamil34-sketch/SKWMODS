package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Czasteczki wokol wlasnej postaci i przy zdarzeniach. */
final class Particles {
    private static boolean wasGround = true, wasWater;
    private static double lastX, lastY, lastZ, fallSpeed;
    private static int lastHurt, lastXp = -1, ticks;
    private static Object lastLevel;

    static DustParticleOptions rainbow() {
        float hue = (System.currentTimeMillis() % 2000) / 2000f;
        return new DustParticleOptions(Mth.hsvToRgb(hue, 0.9f, 1.0f), 1.0f);
    }

    static void burst(Minecraft mc, ParticleOptions type, double x, double y, double z, int count, double spread) {
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(type, x + (Math.random() - 0.5) * spread, y + (Math.random() - 0.5) * spread * 0.4,
                    z + (Math.random() - 0.5) * spread, (Math.random() - 0.5) * 0.2, Math.random() * 0.1,
                    (Math.random() - 0.5) * 0.2);
        }
    }

    static void crit(Minecraft mc, LivingEntity target) {
        // Warunki krytyka z gry: atak podczas spadania
        boolean falling = !mc.player.onGround() && mc.player.getDeltaMovement().y < 0
                && !mc.player.isInWater() && !mc.player.onClimbable() && !mc.player.isSprinting();
        if (Config.Option.CRITFX.on && falling) {
            burst(mc, rainbow(), target.getX(), target.getY() + 1, target.getZ(), 30, 1.2);
        }
    }

    static void tick(Minecraft mc) {
        ticks++;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        boolean ground = mc.player.onGround(), water = mc.player.isInWater();
        int xp = mc.player.totalExperience;
        boolean third = !mc.options.getCameraType().isFirstPerson();

        if (mc.level != lastLevel) {
            lastLevel = mc.level;
        } else {
            double moved = (x - lastX) * (x - lastX) + (y - lastY) * (y - lastY) + (z - lastZ) * (z - lastZ);
            if (Config.Option.TPFX.on && moved > 64) burst(mc, ParticleTypes.PORTAL, x, y + 1, z, 60, 1.5);
            if (Config.Option.WATERFX.on && water && !wasWater) burst(mc, ParticleTypes.SPLASH, x, y + 0.6, z, 40, 1.2);
            if (Config.Option.JUMPFX.on && wasGround && !ground && mc.player.getDeltaMovement().y > 0.2) {
                burst(mc, ParticleTypes.CLOUD, lastX, lastY + 0.1, lastZ, 8, 0.6);
            }
            if (Config.Option.LANDFX.on && ground && !wasGround && fallSpeed < -0.5) {
                burst(mc, ParticleTypes.POOF, x, y + 0.1, z, 16, 1.0);
            }
            if (Config.Option.HURTFX.on && mc.player.hurtTime > lastHurt) {
                burst(mc, ParticleTypes.DAMAGE_INDICATOR, x, y + 1, z, 10, 0.8);
            }
            if (Config.Option.XPFX.on && lastXp >= 0 && xp > lastXp) {
                burst(mc, ParticleTypes.HAPPY_VILLAGER, x, y + 1, z, 10, 1.0);
            }
        }
        if (Config.Option.SPRINTFX.on && mc.player.isSprinting()) burst(mc, rainbow(), x, y + 0.2, z, 2, 0.4);
        if (Config.Option.BODYGLOW.on && third) burst(mc, ParticleTypes.END_ROD, x, y + 1, z, ticks % 3 == 0 ? 1 : 0, 1.2);
        if (Config.Option.HEARTS.on && third && ticks % 12 == 0) {
            burst(mc, ParticleTypes.HEART, x, y + 2.3, z, 1, 0.4);
        }
        if (Config.Option.RAINFX.on && mc.level.isRaining()) {
            burst(mc, ParticleTypes.FALLING_WATER, x, y + 6, z, 12, 12);
        }

        fallSpeed = mc.player.getDeltaMovement().y;
        lastX = x;
        lastY = y;
        lastZ = z;
        lastHurt = mc.player.hurtTime;
        lastXp = xp;
        wasGround = ground;
        wasWater = water;
    }
}
