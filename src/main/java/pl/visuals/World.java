package pl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Efekty w swiecie: liscie, krysztaly, portale, skrzynie, Elytra. */
final class World {
    private static int ticks;
    private static boolean chestWasOpen;
    private static BlockPos lastChest;

    static void tick(Minecraft mc) {
        ticks++;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();

        if (Config.Option.ELYTRAFX.on && mc.player.isFallFlying()) {
            double yaw = Math.toRadians(mc.player.getYRot());
            for (int side = -1; side <= 1; side += 2) {
                mc.level.addParticle(ParticleTypes.END_ROD, x + Math.cos(yaw) * side * 0.9, y + 0.4,
                        z + Math.sin(yaw) * side * 0.9, 0, 0, 0);
            }
        }
        if (Config.Option.LEAVES.on && ticks % 4 == 0) {
            mc.level.addParticle(ParticleTypes.CHERRY_LEAVES, x + (Math.random() - 0.5) * 14,
                    y + 4 + Math.random() * 3, z + (Math.random() - 0.5) * 14, 0, 0, 0);
        }
        if (Config.Option.CRYSTALFX.on && ticks % 2 == 0) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e.getType() != EntityType.END_CRYSTAL || e.distanceTo(mc.player) > 48) continue;
                double a = ticks * 0.15;
                for (int i = 0; i < 2; i++) {
                    mc.level.addParticle(Particles.rainbow(), e.getX() + Math.cos(a + i * Math.PI) * 1.3, e.getY() + 1,
                            e.getZ() + Math.sin(a + i * Math.PI) * 1.3, 0, 0, 0);
                }
            }
        }
        // Losowe probkowanie zamiast skanowania calej okolicy
        if (Config.Option.PORTALFX.on) {
            BlockPos base = mc.player.blockPosition();
            for (int i = 0; i < 40; i++) {
                BlockPos pos = base.offset((int) (Math.random() * 17) - 8, (int) (Math.random() * 9) - 4,
                        (int) (Math.random() * 17) - 8);
                if (mc.level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
                    mc.level.addParticle(Particles.rainbow(), pos.getX() + Math.random(), pos.getY() + Math.random(),
                            pos.getZ() + Math.random(), 0, 0, 0);
                }
            }
        }

        if (Config.Option.ITEMGLOW.on && ticks % 3 == 0) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (!(e instanceof ItemEntity dropped) || e.distanceTo(mc.player) > 24) continue;
                ItemStack stack = dropped.getItem();
                int color = switch (stack.getRarity().name()) {
                    case "UNCOMMON" -> 0xFFFF55;
                    case "RARE" -> 0x55FFFF;
                    case "EPIC" -> 0xFF55FF;
                    default -> stack.hasFoil() ? 0xAA66FF : 0xFFFFFF;
                };
                mc.level.addParticle(new DustParticleOptions(color, 0.9f), e.getX() + (Math.random() - 0.5) * 0.4,
                        e.getY() + 0.3 + Math.random() * 0.3, e.getZ() + (Math.random() - 0.5) * 0.4, 0, 0, 0);
            }
        }
        if (Config.Option.BREAKOVERLAY.on && ticks % 2 == 0 && mc.screen == null && mc.options.keyAttack.isDown()
                && mc.hitResult instanceof BlockHitResult mined && !mc.level.getBlockState(mined.getBlockPos()).isAir()) {
            outline(mc, mined.getBlockPos());
        }
        if (mc.hitResult instanceof BlockHitResult hit && isChest(mc.level.getBlockState(hit.getBlockPos()))) {
            lastChest = hit.getBlockPos();
            if (Config.Option.CHESTLINE.on && ticks % 4 == 0) outline(mc, lastChest);
        }
        boolean open = mc.screen instanceof ContainerScreen || mc.screen instanceof ShulkerBoxScreen;
        if (Config.Option.CHESTFX.on && open && !chestWasOpen && lastChest != null) {
            Particles.burst(mc, ParticleTypes.END_ROD, lastChest.getX() + 0.5, lastChest.getY() + 1.1,
                    lastChest.getZ() + 0.5, 25, 0.8);
        }
        chestWasOpen = open;
    }

    private static boolean isChest(BlockState state) {
        return state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.ENDER_CHEST);
    }

    // Czasteczki na 12 krawedziach bloku
    private static void outline(Minecraft mc, BlockPos pos) {
        for (double t = 0; t <= 1; t += 0.25) {
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    dot(mc, pos, t, a, b);
                    dot(mc, pos, a, t, b);
                    dot(mc, pos, a, b, t);
                }
            }
        }
    }

    private static void dot(Minecraft mc, BlockPos pos, double x, double y, double z) {
        mc.level.addParticle(Particles.rainbow(), pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0, 0, 0);
    }
}
