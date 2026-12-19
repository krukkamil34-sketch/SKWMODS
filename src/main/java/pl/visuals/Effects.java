package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

/** Stan efektow: fullbright, obrazenia, totem, screenshot, zabicia. */
public final class Effects {
    static long damageUntil, screenshotStart, totemStart;

    private static LivingEntity victim;
    private static int victimTicks, previousHurtTime;
    private static boolean screenshotWasDown, addedNightVision;

    public static void totemPopped() {
        totemStart = System.currentTimeMillis();
    }

    static void attacked(LivingEntity target) {
        victim = target;
        victimTicks = 60;
    }

    static boolean isFullbright(MobEffectInstance effect) {
        return addedNightVision && effect.getEffect().equals(MobEffects.NIGHT_VISION) && !effect.isVisible();
    }

    static void tick(Minecraft mc) {
        boolean f2 = VisualsMod.isKeyDown(GLFW.GLFW_KEY_F2);
        if (f2 && !screenshotWasDown) screenshotStart = System.currentTimeMillis();
        screenshotWasDown = f2;

        if (mc.player == null || mc.level == null) {
            victim = null;
            addedNightVision = false;
            return;
        }

        if (mc.player.hurtTime > previousHurtTime) damageUntil = System.currentTimeMillis() + 350;
        previousHurtTime = mc.player.hurtTime;

        // Noktowizja tylko po stronie klienta; nie nadpisuje prawdziwej mikstury
        MobEffectInstance night = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (Config.Option.FULLBRIGHT.on) {
            if (night == null) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            if (night != null && !night.isVisible()) mc.player.removeEffect(MobEffects.NIGHT_VISION);
            addedNightVision = false;
        }

        if (victim != null) {
            if (victim.isDeadOrDying()) {
                Sounds.play("kill", false);
                if (Config.Option.KILL.on) {
                    for (int i = 0; i < 40; i++) {
                        mc.level.addParticle(ParticleTypes.TOTEM_OF_UNDYING,
                                victim.getX(), victim.getY() + 1, victim.getZ(),
                                Math.random() - 0.5, Math.random(), Math.random() - 0.5);
                    }
                }
                victim = null;
            } else if (--victimTicks <= 0) {
                victim = null;
            }
        }
    }
}
