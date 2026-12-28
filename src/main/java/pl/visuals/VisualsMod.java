package pl.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class VisualsMod implements ClientModInitializer {
    public static final String[] MENU_KEYS = {"Lewy Shift (tap)", "Prawy Shift", "Prawy Ctrl", "Insert", "Prawy Alt"};
    private static final int[] MENU_CODES = {GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT,
            GLFW.GLFW_KEY_RIGHT_CONTROL, GLFW.GLFW_KEY_INSERT, GLFW.GLFW_KEY_RIGHT_ALT};
    private boolean menuKeyWasDown, f8Was;
    private long menuKeyDownAt;

    public static boolean isKeyDown(int key) {
        return GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), key) == GLFW.GLFW_PRESS;
    }

    public static boolean zooming() {
        return Config.Option.ZOOM.on && Minecraft.getInstance().screen == null && isKeyDown(GLFW.GLFW_KEY_C);
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Sounds.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> Elements.sessionStart = System.currentTimeMillis());
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            hookScreen(screen);
            // Na koncu: AnimFx.end zamyka transformacje dopiero po wszystkich dekoracjach ekranu
            ScreenFx.hook(screen);
        });
        if (Boolean.getBoolean("skw.audit")) Audit.register();
        registerEvents();
    }

    private static void hookScreen(net.minecraft.client.gui.screens.Screen screen) {
        {
            if (screen instanceof AbstractContainerScreen) {
                ScreenEvents.afterRender(screen).register((sc, graphics, mouseX, mouseY, delta) -> {
                    Guard.run("inv.deco", () -> {
                        if (Config.Option.INVDECO.on) Fancy.frame(graphics, System.currentTimeMillis());
                        ItemFx.container(graphics, sc, mouseX, mouseY);
                    });
                });
            }
            if (screen instanceof BookViewScreen || screen instanceof BookEditScreen) {
                ScreenEvents.beforeRender(screen).register((sc, graphics, mouseX, mouseY, delta) ->
                        Guard.run("book.before", () -> ItemFx.bookBefore(graphics, sc)));
                ScreenEvents.afterRender(screen).register((sc, graphics, mouseX, mouseY, delta) ->
                        Guard.run("book.after", () -> ItemFx.bookAfter(graphics, sc)));
            }
            boolean title = screen instanceof TitleScreen;
            if (title) {
                ScreenEvents.beforeRender(screen).register((sc, graphics, mouseX, mouseY, delta) -> {
                    if (Config.Option.TITLEBG.on) TitleArt.background(graphics);
                });
                ScreenEvents.afterRender(screen).register((sc, graphics, mouseX, mouseY, delta) -> {
                    if (Config.Option.TITLEBG.on) TitleArt.title(graphics);
                });
            }
            if (!title && !(screen instanceof PauseScreen)) return;
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
                if (title ? Config.Option.TITLEANIM.on : Config.Option.PAUSEANIM.on) {
                    Guard.run("fancy.decorate", () -> Fancy.decorate(graphics, System.currentTimeMillis(), title));
                }
            });
        }
    }

    private void registerEvents() {
        ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> {
            Minecraft mc = Minecraft.getInstance();
            if (Config.Option.BREAKFX.on && mc.level != null) {
                Particles.burst(mc, Particles.rainbow(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 1.0);
            }
        });
        HudRenderCallback.EVENT.register((graphics, delta) -> Hud.render(graphics));
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) ->
                Guard.run("tooltip", () -> ItemFx.tooltip(stack, lines)));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> AnimFx.chat());
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> AnimFx.chat());
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) {
                Guard.run("attack", () -> {
                    Combat.attack(living);
                    Effects.attacked(living);
                    Overlay.attacked(living);
                    Particles.crit(Minecraft.getInstance(), living);
                    Hud.flash();
                    if (Config.Option.HIT.on) {
                        for (int i = 0; i < 14; i++) {
                            level.addParticle(ParticleTypes.CRIT,
                                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                                    Math.random() - 0.5, Math.random() - 0.3, Math.random() - 0.5);
                        }
                    }
                });
            }
            return InteractionResult.PASS;
        });
    }

    private void tick(Minecraft mc) {
        int menuKey = Config.get("menukey");
        boolean down = isKeyDown(MENU_CODES[menuKey]);
        long nowMs = System.currentTimeMillis();
        if (down && !menuKeyWasDown) menuKeyDownAt = nowMs;
        // Lewy Shift otwiera menu dopiero po krotkim kliknieciu, zeby skradanie (trzymanie) go nie wywolywalo
        boolean fire = menuKey == 0 ? !down && menuKeyWasDown && nowMs - menuKeyDownAt < 250
                : down && !menuKeyWasDown;
        if (fire) {
            if (mc.screen == null) mc.setScreen(new MenuScreen());
            else if (mc.screen instanceof MenuScreen menu) menu.onClose();
        }
        menuKeyWasDown = down;
        boolean f8 = isKeyDown(GLFW.GLFW_KEY_F8);
        if (f8 && !f8Was && mc.screen == null) Hud.hidden = !Hud.hidden;
        f8Was = f8;

        Hud.tick();
        Guard.run("combat", () -> Combat.tick(mc));
        Guard.run("effects", () -> Effects.tick(mc));
        Guard.run("binds", () -> Binds.tick(mc));
        if (mc.player == null || mc.level == null || mc.isPaused()) return;

        if (Config.Option.SPRINT.on && mc.screen == null && mc.options.keyUp.isDown()
                && !mc.options.keyShift.isDown() && !mc.player.isUsingItem()
                && !mc.player.horizontalCollision && mc.player.getFoodData().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }

        Guard.run("particles", () -> Particles.tick(mc));
        Guard.run("overlay.tick", () -> Overlay.tick(mc));
        Guard.run("world", () -> World.tick(mc));
        Guard.run("aura", () -> Aura.tick(mc));
        Guard.run("player.fx", () -> PlayerFx.tick(mc));
        Guard.run("world.fx", () -> WorldFx.tick(mc));

        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
        if (Config.Option.TRAIL.on && moving) {
            mc.level.addParticle(ParticleTypes.END_ROD, x, y + 0.15, z, 0, 0.01, 0);
        }
        // W pierwszej osobie kapelusz zaslanialby widok
        if (Config.Option.HAT.on && !mc.options.getCameraType().isFirstPerson()) {
            double top = y + mc.player.getBbHeight() + 0.35;
            for (int ring = 1; ring <= 3; ring++) {
                double r = ring * 0.18;
                for (int i = 0; i < ring * 4; i++) {
                    double a = Math.PI * 2 * i / (ring * 4) + mc.player.tickCount * 0.1;
                    mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                            x + Math.cos(a) * r, top - ring * 0.09, z + Math.sin(a) * r, 0, 0, 0);
                }
            }
        }
    }
}
