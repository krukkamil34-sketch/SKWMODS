package pl.visuals;

import static pl.visuals.Config.Option.*;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;

/** Animacje interfejsu: przejscia ekranow, przyciski, hotbar, serca, pasek bossa, czat. */
final class AnimFx {
    private static final Map<Object, Float> HOVER = new WeakHashMap<>();
    private static boolean began;
    private static int slot;
    private static float hotbarX = -1, shownHealth = -1, bossShown = -1;
    private static long lastFrame, chatPulse;

    private AnimFx() {}

    static void chat() {
        chatPulse = System.currentTimeMillis();
    }

    // ------------------------------------------------------------------ ekrany

    /**
     * Lekkie przyblizenie, ktore wraca do normalnego rozmiaru (>1, zeby brzegi zawsze byly zakryte).
     * Ekrany moda maja wlasne animacje.
     */
    static void begin(Screen screen, GuiGraphics g, long opened) {
        began = false;
        if (screen instanceof ThemedScreen) return;
        Config.Option option = screen instanceof AbstractContainerScreen ? SMOOTHINV : MENUTRANS;
        if (!option.on) return;
        float duration = 230f * 100f / Config.get("animSpeed");
        float t = (System.currentTimeMillis() - opened) / duration;
        if (t >= 1f) return;
        float eased = 1f - (1f - t) * (1f - t) * (1f - t);
        float scale = 1f + 0.05f * Fx.strength(option) * (1f - eased);
        float cx = g.guiWidth() / 2f, cy = g.guiHeight() / 2f;
        Gfx.push(g, cx * (1f - scale), cy * (1f - scale), scale);
        began = true;
    }

    static void end(GuiGraphics g) {
        if (!began) return;
        began = false;
        Gfx.pop(g);
    }

    /** Podswietlenie przyciskow pod kursorem: ramka, poswiata i linia wjezdzajaca od lewej. */
    static void buttons(GuiGraphics g, Screen screen, int mouseX, int mouseY) {
        for (var child : screen.children()) {
            if (!(child instanceof AbstractButton button) || !button.isActive()) continue;
            int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
            boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
            float t = HOVER.getOrDefault(button, 0f);
            t += ((over ? 1f : 0f) - t) * 0.22f * Config.get("animSpeed") / 100f;
            t = Mth.clamp(t, 0f, 1f);
            HOVER.put(button, t);
            if (t < 0.03f) continue;
            int rgb = Fx.color(BTNANIM, 0.5f);
            g.fill(x, y, x + w, y + h, Draw.argb(Math.round(30 * t), rgb));
            Draw.frame(g, x - 1, y - 1, w + 2, h + 2, 1, Draw.argb(Math.round(235 * t), rgb));
            int bar = Math.round(w * t);
            if (bar > 0) Draw.gradient(g, x, y + h - 2, bar, 2, 255);
        }
    }

    // ------------------------------------------------------------------ HUD

    static void hud(GuiGraphics g, Minecraft mc, long now) {
        float dt = Math.min(100, now - lastFrame);
        lastFrame = now;
        float speed = Config.get("animSpeed") / 100f;
        if (SMOOTHHOTBAR.on && !mc.player.isSpectator()) hotbar(g, mc, dt * speed);
        if (SMOOTHHP.on && !mc.player.isCreative() && !mc.player.isSpectator()) hearts(g, mc, dt * speed);
        if (SMOOTHBOSS.on) boss(g, mc, dt * speed);
        if (CHATANIM.on) chatBar(g, now);
    }

    // Zaznaczony slot; pusty slot rozpoznajemy po klawiszach 1-9 albo najblizszym pustym
    private static int selected(Minecraft mc) {
        ItemStack held = mc.player.getMainHandItem();
        if (!held.isEmpty()) {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getItem(i) == held) {
                    slot = i;
                    return slot;
                }
            }
        }
        for (int i = 0; i < 9; i++) if (mc.options.keyHotbarSlots[i].isDown()) slot = i;
        if (held.isEmpty() && !mc.player.getInventory().getItem(slot).isEmpty()) {
            int best = slot, distance = 99;
            for (int i = 0; i < 9; i++) {
                if (!mc.player.getInventory().getItem(i).isEmpty() || Math.abs(i - slot) >= distance) continue;
                best = i;
                distance = Math.abs(i - slot);
            }
            slot = best;
        }
        return slot;
    }

    private static void hotbar(GuiGraphics g, Minecraft mc, float dt) {
        int target = selected(mc);
        if (hotbarX < 0) hotbarX = target;
        hotbarX += (target - hotbarX) * Math.min(1f, dt / 70f * Fx.strength(SMOOTHHOTBAR));
        int x = g.guiWidth() / 2 - 92 + Math.round(hotbarX * 20), y = g.guiHeight() - 23;
        int rgb = Fx.color(SMOOTHHOTBAR, 0.5f);
        g.fill(x + 2, y + 2, x + 22, y + 22, Draw.argb(30, rgb));
        Draw.frame(g, x, y, 24, 24, 2, Draw.argb(240, rgb));
    }

    // Biala "smuga" na sercach: pokazuje, ile zdrowia wlasnie ubylo, i znika plynnie
    private static void hearts(GuiGraphics g, Minecraft mc, float dt) {
        float health = Math.min(20f, mc.player.getHealth());
        if (shownHealth < 0 || health > shownHealth) shownHealth = health;
        shownHealth += (health - shownHealth) * Math.min(1f, dt / 520f * Fx.strength(SMOOTHHP));
        float lost = shownHealth - health;
        if (lost < 0.05f) return;
        int x0 = g.guiWidth() / 2 - 91, y = g.guiHeight() - 39;
        int from = x0 + Math.round(health / 2f * 8f), to = x0 + Math.round(shownHealth / 2f * 8f) + 1;
        int alpha = Math.min(170, Math.round(lost * 90f));
        g.fill(from, y, to, y + 9, Draw.argb(alpha, Fx.color(SMOOTHHP, 0f)));
    }

    // Pasek najblizszego bossa (Wither lub Smok Endu) z plynnym spadkiem; pod paskiem z gry
    private static void boss(GuiGraphics g, Minecraft mc, float dt) {
        LivingEntity best = null;
        double distance = 96 * 96;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof WitherBoss) && !(e instanceof EnderDragon)) continue;
            double d = e.distanceToSqr(mc.player);
            if (d < distance && e instanceof LivingEntity living && living.isAlive()) {
                best = living;
                distance = d;
            }
        }
        if (best == null) {
            bossShown = -1;
            return;
        }
        float max = Math.max(1f, best.getMaxHealth()), health = Mth.clamp(best.getHealth() / max, 0f, 1f);
        if (bossShown < 0 || health > bossShown) bossShown = health;
        bossShown += (health - bossShown) * Math.min(1f, dt / 400f);
        int w = 182, x = (g.guiWidth() - w) / 2, y = 40;
        int radius = Config.get("radius") / 2;
        Draw.round(g, x - 2, y - 2, w + 4, 8, radius, Draw.argb(200, Config.get("background")));
        Draw.round(g, x, y, Math.round(w * bossShown), 4, radius, 0xFFFFCC66);
        Draw.round(g, x, y, Math.round(w * health), 4, radius, Draw.argb(255, Draw.accent(health)));
        String label = best.getName().getString() + "  " + Math.round(best.getHealth()) + "/" + Math.round(max);
        Draw.text(g, label, (g.guiWidth() - Draw.width(label)) / 2, y + 8, Draw.argb(255, Config.get("text")));
    }

    // Znacznik przy czacie: wsuwa sie od dolu i gasnie po nowej wiadomosci
    private static void chatBar(GuiGraphics g, long now) {
        long age = now - chatPulse;
        if (age < 0 || age > 1000) return;
        float t = age / 1000f, slide = 1f - (1f - Math.min(1f, t * 4f)) * (1f - Math.min(1f, t * 4f));
        int h = g.guiHeight();
        int rgb = Fx.color(CHATANIM, 0.5f);
        Draw.round(g, 1, h - 48 + Math.round((1f - slide) * 16f), 3, 34, 1,
                Draw.argb(Math.round(240 * (1f - t) * Fx.strength(CHATANIM)), rgb));
    }
}
