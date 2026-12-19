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
            case 0 -> shot("title");
            case 1 -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                mc.setScreen(new MenuScreen());
            }
            case 2 -> shot("visuals");
            case 3 -> ((MenuScreen) mc.screen).show(1, null);
            case 4 -> shot("player");
            case 5 -> ((MenuScreen) mc.screen).show(2, null);
            case 6 -> shot("world");
            case 7 -> ((MenuScreen) mc.screen).show(3, null);
            case 8 -> shot("anim");
            case 9 -> ((MenuScreen) mc.screen).show(4, null);
            case 10 -> shot("items");
            case 11 -> ((MenuScreen) mc.screen).show(5, null);
            case 12 -> shot("hud");
            case 13 -> ((MenuScreen) mc.screen).show(6, null);
            case 14 -> shot("special");
            case 15 -> ((MenuScreen) mc.screen).show(7, null);
            case 16 -> shot("colors");
            case 17 -> ((MenuScreen) mc.screen).show(8, null);
            case 18 -> shot("interface");
            case 19 -> ((MenuScreen) mc.screen).show(9, null);
            case 20 -> shot("settings");
            case 21 -> ((MenuScreen) mc.screen).show(5, Config.Option.FPS);
            case 22 -> shot("module");
            case 23 -> ((MenuScreen) mc.screen).show(1, Config.Option.CHAMS);
            case 24 -> shot("modulefx");
            case 25 -> ((MenuScreen) mc.screen).show(6, Config.Option.VIGNETTE);
            case 26 -> shot("moduleslider");
            case 27 -> mc.setScreen(new HudEditorScreen(null));
            case 28 -> shot("editor");
            default -> {
                System.out.println("SKW AUDIT OK");
                mc.stop();
            }
        }
    }

    private static void shot(String name) {
        System.out.println("SKW SHOT " + name);
        Shot.take(name);
    }
}
