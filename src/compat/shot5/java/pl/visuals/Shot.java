package pl.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** Zrzut ekranu z gry dla 1.21.5+ (tylko test w CI): odczyt klatki jest asynchroniczny, wynik wraca w callbacku. */
final class Shot {
    static void take(String name) {
        Minecraft mc = Minecraft.getInstance();
        Path dir = mc.gameDirectory.toPath().resolve("skwshots");
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            System.err.println("[SKW MODS] Zrzut nieudany: " + e);
            return;
        }
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), (NativeImage image) -> {
            try (image) {
                image.writeToFile(dir.resolve(name + ".png"));
            } catch (Exception e) {
                System.err.println("[SKW MODS] Zrzut nieudany: " + e);
            }
        });
    }
}
