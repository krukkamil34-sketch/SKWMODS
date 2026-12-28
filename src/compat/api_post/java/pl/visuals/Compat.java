package pl.visuals;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

/** Roznice API od 1.21.2: kolor czasteczki jako int, ItemUseAnimation. */
public final class Compat {
    private Compat() {}

    public static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(rgb, size);
    }

    public static boolean eatsOrDrinks(ItemStack stack) {
        ItemUseAnimation use = stack.getUseAnimation();
        return use == ItemUseAnimation.EAT || use == ItemUseAnimation.DRINK;
    }

    public static float cooldown(Player player, ItemStack stack) {
        return player.getCooldowns().getCooldownPercent(stack, 0f);
    }
}
