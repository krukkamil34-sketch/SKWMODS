package pl.visuals;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Obracanie kamery bez obracania postaci, dopoki trzymasz klawisz. */
public final class FreeLook {
    public static final String[] KEY_NAMES = {"Lewy Alt", "V", "G", "X", "Z"};
    private static final int[] KEYS = {GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_X,
            GLFW.GLFW_KEY_Z};
    private static boolean active;
    private static float yaw, pitch;

    public static boolean engaged(Minecraft mc) {
        boolean want = Config.Option.FREELOOK.on && mc.screen == null && mc.player != null
                && VisualsMod.isKeyDown(KEYS[Config.get("flkey")]);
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
