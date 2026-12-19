package pl.skw.freelook;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Obracanie kamery bez obracania postaci, dopoki trzymasz klawisz. */
public final class FreeLook {
    public static KeyMapping key;
    private static boolean active;
    private static float yaw, pitch;

    public static boolean engaged(Minecraft mc) {
        boolean want = key != null && mc.screen == null && mc.player != null && key.isDown();
        if (want && !active) {
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
        }
        active = want;
        return want;
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) dy * 0.15f));
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }
}
