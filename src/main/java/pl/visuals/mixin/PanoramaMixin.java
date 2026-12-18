package pl.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;

/** Wylacza panorame tylko na ekranie tytulowym, zeby bylo widac wlasne tlo. */
@Mixin(PanoramaRenderer.class)
public class PanoramaMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void visuals$noPanorama(CallbackInfo ci) {
        if (Config.Option.TITLEBG.on && Minecraft.getInstance().screen instanceof TitleScreen) ci.cancel();
    }
}
