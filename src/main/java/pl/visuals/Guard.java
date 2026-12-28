package pl.visuals;

import java.util.HashMap;
import java.util.Map;

/**
 * Oslona stabilnosci: blad w jednym efekcie nie moze wywalic gry. Po {@link #LIMIT} bledach
 * dany efekt jest pomijany do restartu, reszta moda dziala dalej. W tescie CI (skw.audit) bledy
 * sa rzucane dalej, zeby test je wykryl.
 */
public final class Guard {
    static final int LIMIT = 3;
    private static final Map<String, Integer> FAILS = new HashMap<>();
    private static final boolean AUDIT = Boolean.getBoolean("skw.audit");

    private Guard() {}

    public static void run(String name, Runnable task) {
        if (FAILS.getOrDefault(name, 0) >= LIMIT) return;
        try {
            task.run();
        } catch (RuntimeException | LinkageError e) {
            failed(name, e);
        }
    }

    /** Zapisuje blad; zwraca true, gdy efekt wlasnie zostal wylaczony. */
    static boolean failed(String name, Throwable e) {
        if (AUDIT) {
            if (e instanceof RuntimeException r) throw r;
            if (e instanceof Error err) throw err;
        }
        int n = FAILS.merge(name, 1, Integer::sum);
        System.err.println("[SKW MODS] Blad w \"" + name + "\" (" + n + "/" + LIMIT + ")"
                + (n >= LIMIT ? ", efekt wylaczony do restartu gry" : ""));
        if (n == 1) e.printStackTrace();
        return n >= LIMIT;
    }

    static boolean dead(String name) {
        return FAILS.getOrDefault(name, 0) >= LIMIT;
    }
}
