package pl.visuals;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.sounds.JOrbisAudioStream;

/**
 * Dzwieki przy zabiciu i trafieniu. Pliki .wav i .ogg z config/skwmods/sounds/kill oraz /hit;
 * gdy folder jest pusty, gra wbudowany, wygenerowany dzwiek.
 */
final class Sounds {
    private record Decoded(byte[] data, AudioFormat format) {}

    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("skwmods").resolve("sounds");
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "skw-sounds");
        thread.setDaemon(true);
        return thread;
    });
    private static final Map<Path, Decoded> CACHE = new HashMap<>();
    private static final Set<Path> FAILED = new HashSet<>();
    private static final Map<String, Decoded> DEFAULTS = new HashMap<>();
    private static final Map<String, List<String>> LISTING = new HashMap<>();
    private static long lastScan;

    static void init() {
        try {
            Files.createDirectories(DIR.resolve("kill"));
            Files.createDirectories(DIR.resolve("hit"));
            Path readme = DIR.resolve("README.txt");
            if (!Files.exists(readme)) {
                Files.writeString(readme, "Wrzuć własne dźwięki (pliki .wav lub .ogg) do folderu kill (zabicie) "
                        + "albo hit (trafienie).\\nW menu moda wybierzesz konkretny plik albo losowy.\\n"
                        + "Pliki mp3 trzeba najpierw zamienić na .ogg lub .wav.\\n");
            }
        } catch (IOException e) {
            System.err.println("[SKW MODS] Nie utworzono folderu dzwiekow: " + e.getMessage());
        }
    }

    static String folder() {
        return "config/skwmods/sounds/";
    }

    /** Lista plikow z folderu; odswiezana co kilka sekund. */
    static synchronized List<String> files(String kind) {
        long now = System.currentTimeMillis();
        if (now - lastScan > 3000) {
            LISTING.clear();
            lastScan = now;
        }
        return LISTING.computeIfAbsent(kind, k -> {
            List<String> names = new ArrayList<>();
            try (Stream<Path> stream = Files.list(DIR.resolve(k))) {
                stream.map(p -> p.getFileName().toString()).filter(Sounds::supported).sorted().forEach(names::add);
            } catch (IOException e) {
                // brak folderu = brak plikow
            }
            return names;
        });
    }

    private static boolean supported(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".wav") || lower.endsWith(".ogg");
    }

    /** Nazwa wybranej pozycji do pokazania w menu. */
    static String label(String kind) {
        List<String> files = files(kind);
        if (files.isEmpty()) return "Wbudowany";
        int sel = Config.get(kind.equals("kill") ? "ksel" : "hsel");
        return sel <= 0 || sel > files.size() ? "Losowy" : files.get(sel - 1);
    }

    static int choices(String kind) {
        return files(kind).size() + 1;
    }

    static void play(String kind, boolean force) {
        Config.Option option = kind.equals("kill") ? Config.Option.KILLSOUND : Config.Option.HITSOUND;
        if (!option.on && !force) return;
        int volume = Config.get("kvol");
        if (volume <= 0) return;
        int sel = Config.get(kind.equals("kill") ? "ksel" : "hsel");
        POOL.execute(() -> {
            try {
                start(pick(kind, sel), volume / 100f);
            } catch (Exception e) {
                System.err.println("[SKW MODS] Nie odtworzono dzwieku: " + e);
            }
        });
    }

    private static Decoded pick(String kind, int sel) throws Exception {
        List<String> files = files(kind);
        if (files.isEmpty()) return DEFAULTS.computeIfAbsent(kind, Sounds::synth);
        String name = sel <= 0 || sel > files.size() ? files.get((int) (Math.random() * files.size()))
                : files.get(sel - 1);
        Path path = DIR.resolve(kind).resolve(name);
        synchronized (CACHE) {
            if (FAILED.contains(path)) return DEFAULTS.computeIfAbsent(kind, Sounds::synth);
            Decoded cached = CACHE.get(path);
            if (cached != null) return cached;
            try {
                Decoded decoded = decode(path);
                if (CACHE.size() > 12) CACHE.clear();
                CACHE.put(path, decoded);
                return decoded;
            } catch (Exception e) {
                FAILED.add(path);
                System.err.println("[SKW MODS] Zly plik dzwieku " + name + ": " + e);
                return DEFAULTS.computeIfAbsent(kind, Sounds::synth);
            }
        }
    }

    private static Decoded decode(Path path) throws Exception {
        if (path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ogg")) {
            try (InputStream in = new BufferedInputStream(Files.newInputStream(path));
                 JOrbisAudioStream ogg = new JOrbisAudioStream(in)) {
                AudioFormat format = ogg.getFormat();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ByteBuffer chunk;
                while ((chunk = ogg.read(8192)).hasRemaining()) {
                    byte[] part = new byte[chunk.remaining()];
                    chunk.get(part);
                    out.write(part);
                }
                return new Decoded(out.toByteArray(), format);
            }
        }
        try (AudioInputStream in = AudioSystem.getAudioInputStream(path.toFile())) {
            return new Decoded(in.readAllBytes(), in.getFormat());
        }
    }

    private static void start(Decoded sound, float volume) throws Exception {
        AudioFormat format = sound.format();
        AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(sound.data()), format,
                sound.data().length / Math.max(1, format.getFrameSize()));
        Clip clip = AudioSystem.getClip();
        clip.open(stream);
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db = (float) (20.0 * Math.log10(Math.max(0.0001f, volume)));
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
        }
        clip.addLineListener(event -> {
            if (event.getType() == LineEvent.Type.STOP) clip.close();
        });
        clip.start();
    }

    // Wbudowane dzwieki: zabicie to trzy rosnace tony, trafienie to krotki klik
    private static Decoded synth(String kind) {
        double[] notes = kind.equals("kill") ? new double[]{660, 880, 1320} : new double[]{1000};
        int noteMs = kind.equals("kill") ? 110 : 45, rate = 44100;
        int per = rate * noteMs / 1000;
        byte[] data = new byte[per * notes.length * 2];
        for (int n = 0; n < notes.length; n++) {
            for (int i = 0; i < per; i++) {
                double t = i / (double) rate, envelope = Math.exp(-i / (per * 0.35));
                double sample = Math.sin(2 * Math.PI * notes[n] * t) * 0.6
                        + Math.sin(2 * Math.PI * notes[n] * 2 * t) * 0.2;
                short value = (short) (sample * envelope * 0.5 * Short.MAX_VALUE);
                int at = (n * per + i) * 2;
                data[at] = (byte) value;
                data[at + 1] = (byte) (value >> 8);
            }
        }
        return new Decoded(data, new AudioFormat(rate, 16, 1, true, false));
    }
}
