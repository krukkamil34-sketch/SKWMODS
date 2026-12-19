package pl.skw.freelook;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** 1.21.4-1.21.8: kategoria klawisza to tekst. */
final class Keys {
    static KeyMapping create() {
        return new KeyMapping("key.skwmodsfreelook.freelook", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.skwmodsfreelook");
    }
}
