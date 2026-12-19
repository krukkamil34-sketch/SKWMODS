package pl.skw.freelook;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** 1.21.11: kategoria klawisza to obiekt. */
final class Keys {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("skwmodsfreelook", "main"));

    static KeyMapping create() {
        return new KeyMapping("key.skwmodsfreelook.freelook", GLFW.GLFW_KEY_LEFT_ALT, CATEGORY);
    }
}
