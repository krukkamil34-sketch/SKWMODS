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
            }
            case 1 -> shot("title");
            case 2 -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                mc.setScreen(new MenuScreen());
            }
            case 3 -> shot("visuals");
            case 4 -> ((MenuScreen) mc.screen).show(1, null);
            case 5 -> shot("player");
            case 6 -> ((MenuScreen) mc.screen).show(2, null);
            case 7 -> shot("world");
            case 8 -> ((MenuScreen) mc.screen).show(3, null);
            case 9 -> shot("anim");
            case 10 -> ((MenuScreen) mc.screen).show(4, null);
            case 11 -> shot("items");
            case 12 -> ((MenuScreen) mc.screen).show(5, null);
            case 13 -> shot("hud");
            case 14 -> ((MenuScreen) mc.screen).show(6, null);
            case 15 -> shot("special");
            case 16 -> ((MenuScreen) mc.screen).show(7, null);
            case 17 -> shot("colors");
            case 18 -> ((MenuScreen) mc.screen).show(8, null);
            case 19 -> shot("interface");
            case 20 -> ((MenuScreen) mc.screen).show(9, null);
            case 21 -> shot("settings");
            case 22 -> ((MenuScreen) mc.screen).show(5, Config.Option.FPS);
            case 23 -> shot("module");
            case 24 -> ((MenuScreen) mc.screen).show(1, Config.Option.CHAMS);
            case 25 -> shot("modulefx");
            case 26 -> ((MenuScreen) mc.screen).show(6, Config.Option.VIGNETTE);
            case 27 -> shot("moduleslider");
            case 28 -> mc.setScreen(new HudEditorScreen(null));
            case 29 -> shot("editor");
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
