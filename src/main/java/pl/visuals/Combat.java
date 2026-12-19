package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/** Liczy trafienia potwierdzone przez serwer (cel dostal hurtTime). */
public final class Combat {
    static int combo;
    static long lastHit;

    private static LivingEntity pending;
    private static int pendingTicks, previousHurtTime, previousOwnHurtTime;

    static void attack(LivingEntity target) {
        pending = target;
        pendingTicks = 20;
        previousHurtTime = target.hurtTime;
    }

    static void tick(Minecraft mc) {
        if (mc.player == null) {
            combo = 0;
            pending = null;
            return;
        }
        if (mc.player.hurtTime > previousOwnHurtTime) combo = 0;
        previousOwnHurtTime = mc.player.hurtTime;

        if (pending != null) {
            if (pending.hurtTime > previousHurtTime) {
                combo++;
                Sounds.play("hit", false);
                lastHit = System.currentTimeMillis();
                pending = null;
            } else {
                previousHurtTime = pending.hurtTime;
                if (--pendingTicks <= 0) pending = null;
            }
        }
        if (combo > 0 && System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }
}
