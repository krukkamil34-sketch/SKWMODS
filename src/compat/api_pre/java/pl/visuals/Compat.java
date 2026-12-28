package pl.visuals;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;

/** Roznice API do 1.21.1: kolor czasteczki jako Vector3f, UseAnim. */
public final class Compat {
    private Compat() {}

    public static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(Vec3.fromRGB24(rgb).toVector3f(), size);
    }

    public static boolean eatsOrDrinks(ItemStack stack) {
        UseAnim use = stack.getUseAnimation();
        return use == UseAnim.EAT || use == UseAnim.DRINK;
    }

    public static float cooldown(Player player, ItemStack stack) {
        return player.getCooldowns().getCooldownPercent(stack.getItem(), 0f);
    }
}
