package pl.visuals;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Elementy HUD: kazdy ma pozycje, rozmiar, kolor i przezroczystosc. */
final class Elements {
    static final int[] PALETTE = {-1, 0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5599FF,
            0xAA66FF, 0xFF66CC};
    static final String[] PALETTE_NAMES = {"Motyw", "Biały", "Czerwony", "Pomarańczowy", "Żółty", "Zielony",
            "Błękitny", "Niebieski", "Fioletowy", "Różowy"};

    enum Anchor { TOP_LEFT, TOP_RIGHT, FIXED }

    private interface Content {
        /** Zwraca false, gdy nie ma czego pokazac. W edytorze sample = true. */
        boolean measure(Element e, Minecraft mc, boolean sample);
    }

    static final class Element {
        final Config.Option option;
        final Anchor anchor;
        final float defaultX, defaultY;
        private final Content content;
        float x = -1, y = -1;
        int scale = 100, color = 0, alpha = 60;
        // Wynik ostatniego pomiaru i rysowania, w pikselach ekranu
        int w, h, drawX, drawY;
        /** Ile razy rysowanie elementu rzucilo wyjatek; po Guard.LIMIT element jest pomijany do restartu. */
        int failures;
        private final List<String> lines = new ArrayList<>();
        private Runner custom;

        Element(Config.Option option, Anchor anchor, float x, float y, Content content) {
            this.option = option;
            this.anchor = anchor;
            this.defaultX = x;
            this.defaultY = y;
            this.content = content;
        }

        void reset() {
            x = -1;
            y = -1;
            scale = 100;
            color = 0;
            alpha = 60;
        }

        int textColor() {
            return color == 0 ? Config.get("text") : PALETTE[color];
        }

        int pixelWidth() {
            return w * scale / 100;
        }

        int pixelHeight() {
            return h * scale / 100;
        }
    }

    private interface Runner {
        void draw(GuiGraphics g, Minecraft mc, Element e);
    }

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    static long sessionStart = System.currentTimeMillis();
    static final List<Element> ALL = new ArrayList<>();

    private static boolean text(Element e, String... lines) {
        e.custom = null;
        e.lines.clear();
        int width = 0;
        for (String line : lines) {
            e.lines.add(line);
            width = Math.max(width, Draw.width(line));
        }
        e.w = width + 8;
        e.h = lines.length * 11 + 3;
        return lines.length > 0;
    }

    private static boolean custom(Element e, int w, int h, Runner runner) {
        e.lines.clear();
        e.w = w;
        e.h = h;
        e.custom = runner;
        return true;
    }

    private static void add(Config.Option option, Anchor anchor, float x, float y, Content content) {
        ALL.add(new Element(option, anchor, x, y, content));
    }

    static {
        add(Config.Option.FPS, Anchor.TOP_LEFT, 0, 0, (e, mc, s) -> text(e, "FPS: " + mc.getFps()));
        add(Config.Option.RAM, Anchor.TOP_LEFT, 0, 0, (e, mc, s) -> {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576, max = rt.maxMemory() / 1048576;
            return text(e, "RAM: " + used + " / " + max + " MB");
        });
        add(Config.Option.CPS, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> text(e, "CPS: " + Hud.leftCps() + " | " + Hud.rightCps()));
        add(Config.Option.COORDS, Anchor.TOP_LEFT, 0, 0, Elements::coords);
        add(Config.Option.KEYS, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> custom(e, 66, 86, (g, m, el) -> Hud.keystrokes(g, m, el)));
        add(Config.Option.SPRINT, Anchor.TOP_LEFT, 0, 0, (e, mc, s) -> text(e, "Sprint: ON"));
        add(Config.Option.POTION, Anchor.TOP_LEFT, 0, 0, Elements::potions);

        add(Config.Option.CLOCK, Anchor.TOP_RIGHT, 0, 0,
                (e, mc, s) -> text(e, "Godzina: " + LocalTime.now().format(CLOCK)));
        add(Config.Option.PING, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            PlayerInfo info = s || mc.getConnection() == null ? null
                    : mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return (s || info != null) && text(e, "Ping: " + (info == null ? 42 : info.getLatency()) + " ms");
        });
        add(Config.Option.BIOME, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> text(e, "Biom: " + (s ? "plains" : biome(mc))));
        add(Config.Option.WORLDTIME, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            long t = s ? 6000 : mc.level.getDayTime();
            return text(e, String.format("Dzień %d, %02d:%02d", t / 24000 + 1, (t / 1000 + 6) % 24,
                    (t % 1000) * 60 / 1000));
        });
        add(Config.Option.WEATHER, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> text(e, "Pogoda: "
                + (s ? "Czysto" : mc.level.isThundering() ? "Burza" : mc.level.isRaining() ? "Deszcz" : "Czysto")));
        add(Config.Option.ARROWS, Anchor.TOP_RIGHT, 0, 0,
                (e, mc, s) -> text(e, "Strzały: " + (s ? 64 : count(mc, false))));
        add(Config.Option.TOTEMS, Anchor.TOP_RIGHT, 0, 0,
                (e, mc, s) -> text(e, "Totemy: " + (s ? 2 : count(mc, true))));

        add(Config.Option.SESSION, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            long sec = (System.currentTimeMillis() - sessionStart) / 1000;
            String where = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Singleplayer";
            return text(e, String.format("Sesja: %d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60), where);
        });
        add(Config.Option.WORLDINFO, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            String id = s || mc.level == null ? "overworld" : String.valueOf(mc.level.dimension());
            String dim = id.contains("nether") ? "Nether" : id.contains("end") ? "End" : "Overworld";
            long day = s || mc.level == null ? 1 : mc.level.getDayTime() / 24000 + 1;
            String diff = s || mc.level == null ? "NORMAL" : mc.level.getDifficulty().name();
            return text(e, "Wymiar: " + dim, "Dzień: " + day, "Trudność: " + diff);
        });
        add(Config.Option.DIRARROW, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            String[] arrows = {"↓", "↙", "←", "↖", "↑", "↗", "→", "↘"}, points = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            float yaw = mc.player == null ? 180 : ((mc.player.getYRot() % 360) + 360) % 360;
            int i = Math.round(yaw / 45f) % 8;
            return text(e, arrows[i] + " " + points[i]);
        });
        add(Config.Option.INVPREVIEW, Anchor.FIXED, 0.5f, 0.15f,
                (e, mc, s) -> custom(e, 164, 56, Elements::inventory));
        add(Config.Option.COOLDOWN, Anchor.FIXED, 0.5f, 0.78f,
                (e, mc, s) -> custom(e, 90, 22, Elements::cooldowns));
        add(Config.Option.COMPASS, Anchor.FIXED, 0.5f, 0.02f,
                (e, mc, s) -> custom(e, 160, 16, Elements::compass));
        add(Config.Option.ARMOR, Anchor.FIXED, 1f, 0.62f,
                (e, mc, s) -> custom(e, 48, 80, (g, m, el) -> armor(g, m, el, s)));
        add(Config.Option.TARGET, Anchor.FIXED, 0.68f, 0.62f, (e, mc, s) -> {
            Player p = !s && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Player other
                    ? other : null;
            if (!s && p == null) return false;
            return p == null ? text(e, "Gracz", "HP: 20.0  Zbroja: 15", "Dystans: 2.5")
                    : text(e, p.getName().getString(),
                    String.format("HP: %.1f  Zbroja: %d", p.getHealth(), p.getArmorValue()),
                    String.format("Dystans: %.1f", mc.player.distanceTo(p)));
        });
        add(Config.Option.COMBO, Anchor.FIXED, 0.5f, 0.57f,
                (e, mc, s) -> (s || Combat.combo > 0) && text(e, "COMBO x" + (s ? 5 : Combat.combo)));
        add(Config.Option.HEALTHBAR, Anchor.FIXED, 0f, 0.97f,
                (e, mc, s) -> custom(e, 104, 14, (g, m, el) -> Overlay.healthBar(g, m, el, s)));
        add(Config.Option.WATERMARK, Anchor.FIXED, 1f, 0.99f,
                (e, mc, s) -> custom(e, Draw.width("SKW MODS") + 6, 13, Elements::watermark));

        // HUD Extras
        add(Config.Option.DIRHUD, Anchor.FIXED, 0.5f, 0.1f,
                (e, mc, s) -> custom(e, 72, 34, (g, m, el) -> HudExtras.direction(g, m, el)));
        add(Config.Option.LIGHT, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> custom(e, 98, 15, (g, m, el) -> HudExtras.light(g, m, el, s)));
        add(Config.Option.FPSGRAPH, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> custom(e, 128, 30, (g, m, el) -> HudExtras.fpsGraph(g, m, el)));
        add(Config.Option.MEMGRAPH, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> custom(e, 128, 30, (g, m, el) -> HudExtras.memGraph(g, m, el)));
        add(Config.Option.WORLDAGE, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            long t = s || mc.level == null ? 123456 : mc.level.getGameTime();
            return text(e, String.format("Wiek świata: %d dni %d h", t / 24000, t % 24000 / 1000));
        });
        add(Config.Option.CHUNKS, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            BlockPos pos = s || mc.player == null ? new BlockPos(100, 64, -200) : mc.player.blockPosition();
            return text(e, "Chunk: " + (pos.getX() >> 4) + ", " + (pos.getZ() >> 4),
                    "W chunku: " + (pos.getX() & 15) + ", " + pos.getY() + ", " + (pos.getZ() & 15));
        });
        add(Config.Option.ENTCOUNT, Anchor.TOP_RIGHT, 0, 0, (e, mc, s) -> {
            int all = s ? 48 : 0, living = s ? 12 : 0, items = s ? 5 : 0;
            if (!s && mc.level != null) {
                for (Entity entity : mc.level.entitiesForRendering()) {
                    all++;
                    if (entity instanceof LivingEntity) living++;
                    else if (entity instanceof ItemEntity) items++;
                }
            }
            return text(e, "Encje: " + all, "Moby: " + living + "  Przedmioty: " + items);
        });
        add(Config.Option.BLOCKCOUNT, Anchor.TOP_LEFT, 0, 0, (e, mc, s) -> {
            if (s || mc.player == null) return text(e, "Blok: Cobblestone", "W ekwipunku: 640 (10 st.)");
            ItemStack held = mc.player.getMainHandItem();
            if (held.isEmpty()) return text(e, "Blok: brak w ręce");
            int total = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack item = mc.player.getInventory().getItem(i);
                if (item.is(held.getItem())) total += item.getCount();
            }
            int stack = Math.max(1, held.getMaxStackSize());
            return text(e, "Blok: " + held.getHoverName().getString(),
                    "W ekwipunku: " + total + " (" + total / stack + " st. + " + total % stack + ")");
        });
        add(Config.Option.SPEEDO, Anchor.TOP_LEFT, 0, 0,
                (e, mc, s) -> text(e, String.format("Prędkość: %.1f b/s", s ? 5.6 : speed(mc))));
        add(Config.Option.LOOKAT, Anchor.FIXED, 0.5f, 0.2f, (e, mc, s) -> {
            String name = s ? "Stone" : lookingAt(mc);
            return name != null && text(e, "Patrzysz na: " + name);
        });
        add(Config.Option.FOODHUD, Anchor.TOP_LEFT, 0, 0, (e, mc, s) -> {
            int food = s ? 18 : mc.player.getFoodData().getFoodLevel();
            float saturation = s ? 4.2f : mc.player.getFoodData().getSaturationLevel();
            return text(e, "Głód: " + food + "/20", String.format("Nasycenie: %.1f", saturation));
        });
        add(Config.Option.MIRROR, Anchor.FIXED, 0.01f, 0.35f,
                (e, mc, s) -> custom(e, 40, 92, (g, m, el) -> HudExtras.mirror(g, m, el)));
    }

    static Element byOption(Config.Option option) {
        for (Element e : ALL) if (e.option == option) return e;
        return null;
    }

    static void reset() {
        ALL.forEach(Element::reset);
    }

    static void save(Properties p) {
        for (Element e : ALL) {
            p.setProperty("hud." + e.option.name(), e.x + "," + e.y + "," + e.scale + "," + e.color + "," + e.alpha);
        }
    }

    static void load(Properties p) {
        for (Element e : ALL) {
            String[] v = p.getProperty("hud." + e.option.name(), "").split(",");
            if (v.length != 5) continue;
            try {
                e.x = Math.min(1f, Float.parseFloat(v[0]));
                e.y = Math.min(1f, Float.parseFloat(v[1]));
                e.scale = Math.max(50, Math.min(300, Integer.parseInt(v[2])));
                e.color = Math.floorMod(Integer.parseInt(v[3]), PALETTE.length);
                e.alpha = Math.max(0, Math.min(100, Integer.parseInt(v[4])));
            } catch (NumberFormatException ex) {
                e.reset();
            }
        }
    }

    /** Rysuje wlaczone elementy. Nieprzesuniete ukladaja sie jeden pod drugim. */
    static void render(GuiGraphics g, Minecraft mc, boolean sample) {
        int sw = g.guiWidth(), sh = g.guiHeight(), gap = Config.get("spacing");
        int left = 4, right = 4;
        for (Element e : ALL) {
            e.w = 0;
            if (!e.option.on || e.failures >= Guard.LIMIT) continue;
            try {
                if (!e.content.measure(e, mc, sample)) continue;
                int w = e.pixelWidth(), h = e.pixelHeight();
                if (e.x >= 0) {
                    e.drawX = Math.round(e.x * (sw - w));
                    e.drawY = Math.round(e.y * (sh - h));
                } else if (e.anchor == Anchor.TOP_LEFT) {
                    e.drawX = 4;
                    e.drawY = left;
                    left += h + gap;
                } else if (e.anchor == Anchor.TOP_RIGHT) {
                    e.drawX = sw - w - 4;
                    e.drawY = right;
                    right += h + gap;
                } else {
                    e.drawX = Math.round(e.defaultX * (sw - w));
                    e.drawY = Math.round(e.defaultY * (sh - h));
                }
                Gfx.push(g, e.drawX, e.drawY, e.scale / 100f);
                try {
                    if (e.custom != null) {
                        e.custom.draw(g, mc, e);
                    } else {
                        Draw.panel(g, 0, 0, e.w, e.h, e.alpha);
                        for (int i = 0; i < e.lines.size(); i++) {
                            Draw.text(g, e.lines.get(i), 4, 3 + i * 11, Draw.argb(255, e.textColor()));
                        }
                    }
                } finally {
                    Gfx.pop(g);
                }
            } catch (RuntimeException | LinkageError ex) {
                e.w = 0;
                Guard.failed("hud." + e.option.name(), ex);
                e.failures++;
            }
        }
    }

    private static ItemStack[] cooldownItems;

    private static void cooldowns(GuiGraphics g, Minecraft mc, Element e) {
        if (cooldownItems == null) {
            cooldownItems = new ItemStack[]{new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.GOLDEN_APPLE),
                    new ItemStack(Items.SHIELD), new ItemStack(Items.CHORUS_FRUIT)};
        }
        Draw.panel(g, 0, 0, e.w, e.h, e.alpha);
        for (int i = 0; i < cooldownItems.length; i++) {
            int x = 3 + i * 22;
            if (mc.level != null) g.renderItem(cooldownItems[i], x, 3);
            float p = mc.player == null ? (System.currentTimeMillis() % 3000) / 3000f
                    : Compat.cooldown(mc.player, cooldownItems[i]);
            if (p > 0) g.fill(x, 19 - Math.round(16 * p), x + 16, 19, 0x90FFFFFF);
        }
    }

    private static void inventory(GuiGraphics g, Minecraft mc, Element e) {
        Draw.panel(g, 0, 0, e.w, e.h, e.alpha);
        if (mc.player == null) return;
        for (int i = 0; i < 27; i++) {
            ItemStack item = mc.player.getInventory().getItem(9 + i);
            if (item.isEmpty()) continue;
            int x = 2 + (i % 9) * 18, y = 2 + (i / 9) * 18;
            g.renderItem(item, x, y);
            g.renderItemDecorations(mc.font, item, x, y);
        }
    }

    /** Maly podglad elementu w menu; pomija duze elementy. */
    static void preview(GuiGraphics g, Minecraft mc, Element e, int x, int y) {
        if (mc.level == null || mc.player == null || !e.content.measure(e, mc, true) || e.h > 30) return;
        Gfx.push(g, x, y, 1f);
        if (e.custom != null) {
            e.custom.draw(g, mc, e);
        } else {
            Draw.panel(g, 0, 0, e.w, e.h, e.alpha);
            for (int i = 0; i < e.lines.size(); i++) Draw.text(g, e.lines.get(i), 4, 3 + i * 11, Draw.argb(255, e.textColor()));
        }
        Gfx.pop(g);
    }

    private static boolean coords(Element e, Minecraft mc, boolean sample) {
        double x = sample ? 100 : mc.player.getX(), y = sample ? 64 : mc.player.getY();
        double z = sample ? -200 : mc.player.getZ();
        String dir = sample ? "north" : mc.player.getDirection().getName();
        if (Config.coordStyle == 1) {
            return text(e, String.format("X: %.1f", x), String.format("Y: %.1f", y),
                    String.format("Z: %.1f  [%s]", z, dir));
        }
        String main = String.format("XYZ: %.0f %.0f %.0f  [%s]", x, y, z, dir);
        if (Config.coordStyle == 2) {
            String id = sample ? "overworld" : String.valueOf(mc.level.dimension());
            if (id.contains("the_nether")) return text(e, main, String.format("Overworld: %.0f %.0f", x * 8, z * 8));
            if (id.contains("overworld")) return text(e, main, String.format("Nether: %.0f %.0f", x / 8, z / 8));
        }
        return text(e, main);
    }

    private static boolean potions(Element e, Minecraft mc, boolean sample) {
        if (sample) return text(e, "Speed 2  1:30", "Strength 1  0:45");
        List<String> lines = new ArrayList<>();
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (Effects.isFullbright(effect)) continue;
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
            lines.add(effect.getEffect().value().getDisplayName().getString() + " "
                    + (effect.getAmplifier() + 1) + "  " + time);
        }
        return text(e, lines.toArray(new String[0]));
    }

    private static double smoothSpeed;

    // Predkosc pozioma z wektora ruchu (blokow na sekunde), wygladzona; w pojezdzie liczy sie pojazd
    private static double speed(Minecraft mc) {
        Entity mover = mc.player.getRootVehicle();
        double now = mover.getDeltaMovement().horizontalDistance() * 20;
        smoothSpeed += (now - smoothSpeed) * 0.15;
        return smoothSpeed < 0.05 ? 0 : smoothSpeed;
    }

    private static String lookingAt(Minecraft mc) {
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            return mc.level.getBlockState(block.getBlockPos()).getBlock().getName().getString();
        }
        if (hit instanceof EntityHitResult entity) return entity.getEntity().getName().getString();
        return null;
    }

    private static int count(Minecraft mc, boolean totems) {
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack item = mc.player.getInventory().getItem(i);
            boolean match = totems ? item.is(Items.TOTEM_OF_UNDYING)
                    : item.is(Items.ARROW) || item.is(Items.SPECTRAL_ARROW) || item.is(Items.TIPPED_ARROW);
            if (match) total += item.getCount();
        }
        return total;
    }

    // toString() klucza jest taki sam w kazdej wersji, w przeciwienstwie do nazw metod
    private static String biome(Minecraft mc) {
        String key = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(Object::toString).orElse("?");
        return key.substring(key.lastIndexOf(':') + 1).replace("]", "").replace('_', ' ');
    }

    private static void compass(GuiGraphics g, Minecraft mc, Element e) {
        String[] points = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        float yaw = mc.player == null ? 180 : ((mc.player.getYRot() % 360) + 360) % 360;
        Draw.panel(g, 0, 0, 160, 16, e.alpha);
        for (int i = 0; i < points.length; i++) {
            float diff = ((i * 45 - yaw + 540) % 360) - 180;
            int x = 80 + Math.round(diff * 1.1f);
            int half = Draw.width(points[i]) / 2;
            if (Math.abs(x - 80) <= 78 - half) {
                Draw.text(g, points[i], x - half, 4, Draw.argb(255, i == 4 ? Draw.accent(0) : e.textColor()));
            }
        }
    }

    private static void armor(GuiGraphics g, Minecraft mc, Element e, boolean sample) {
        ItemStack[] demo = sample ? new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET),
                new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS),
                new ItemStack(Items.DIAMOND_BOOTS)} : null;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            // Bez swiata przedmiotow nie da sie narysowac
            if (mc.level == null) {
                Draw.text(g, "100%", 4, i * 20 + 4, Draw.argb(255, e.textColor()));
                continue;
            }
            ItemStack item = sample ? demo[i] : mc.player.getItemBySlot(slots[i]);
            if (item.isEmpty()) continue;
            g.renderItem(item, 30, i * 20);
            if (item.isDamageableItem()) {
                int percent = (item.getMaxDamage() - item.getDamageValue()) * 100 / item.getMaxDamage();
                String label = percent + "%";
                int color = percent > 50 ? e.textColor() : percent > 20 ? 0xFFFF55 : 0xFF5555;
                Draw.text(g, label, 27 - Draw.width(label), i * 20 + 4, Draw.argb(255, color));
            }
        }
    }

    private static void watermark(GuiGraphics g, Minecraft mc, Element e) {
        String name = "SKW MODS";
        int x = 3;
        for (int i = 0; i < name.length(); i++) {
            String letter = String.valueOf(name.charAt(i));
            Draw.text(g, letter, x, 2, Draw.argb(255, e.color == 0 ? Draw.accent(i / 8f) : e.textColor()));
            x += Draw.width(letter);
        }
    }
}
