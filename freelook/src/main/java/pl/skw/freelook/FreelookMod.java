package pl.skw.freelook;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class FreelookMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Klawisz pojawia sie w Opcje -> Sterowanie, w kategorii SKWMODS FREELOOK
        FreeLook.key = KeyBindingHelper.registerKeyBinding(Keys.create());
        // Test w CI: wymusza nalozenie mixinow i zamyka gre
        if (Boolean.getBoolean("freelook.audit")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                System.out.println("FREELOOK AUDIT OK");
                client.stop();
            });
        }
    }
}
