package pl.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** Test w CI: sprawdza mixiny, przechodzi po ekranach (do zrzutow) i zamyka gre. */
final class Audit {
    private static int ticks, step;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Audit::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.getOverlay() != null) return;
        if (ticks++ % 100 != 0) return;
        switch (step++) {
            case 0 -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                mc.setScreen(new MenuScreen());
            }
            case 1 -> shot("visuals");
            case 2 -> ((MenuScreen) mc.screen).show(1, null);
            case 3 -> shot("hud");
            case 4 -> ((MenuScreen) mc.screen).show(2, null);
            case 5 -> shot("colors");
            case 6 -> ((MenuScreen) mc.screen).show(5, null);
            case 7 -> shot("settings");
            case 8 -> ((MenuScreen) mc.screen).show(1, Config.Option.FPS);
            case 9 -> shot("module");
            case 10 -> mc.setScreen(new HudEditorScreen(null));
            case 11 -> shot("editor");
            default -> {
                System.out.println("SKW AUDIT OK");
                mc.stop();
            }
        }
    }

    private static void shot(String name) {
        System.out.println("SKW SHOT " + name);
    }
}
