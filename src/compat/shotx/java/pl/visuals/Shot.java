package pl.visuals;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;

/**
 * Zrzut ekranu dla 1.21.5+ (tylko test w CI): prosi skrypt workflow o zrzut pulpitu Xvfb
 * (plik .req) i czeka na potwierdzenie (.done). Bez skryptu po chwili idzie dalej.
 */
final class Shot {
    static void take(String name) {
        Minecraft mc = Minecraft.getInstance();
        try {
            Path dir = mc.gameDirectory.toPath().resolve("skwshots");
            Files.createDirectories(dir);
            Path done = dir.resolve(name + ".done");
            Files.deleteIfExists(done);
            Files.writeString(dir.resolve(name + ".req"), "");
            for (int i = 0; i < 60 && !Files.exists(done); i++) Thread.sleep(50);
        } catch (Exception e) {
            System.err.println("[SKW MODS] Zrzut nieudany: " + e);
        }
    }
}
