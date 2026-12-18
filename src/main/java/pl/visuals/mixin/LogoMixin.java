package pl.visuals.mixin;

import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;

/** Usuwa napis Minecraft z ekranu tytulowego. */
@Mixin(LogoRenderer.class)
public class LogoMixin {
    @Inject(method = "renderLogo", at = @At("HEAD"), cancellable = true)
    private void visuals$noLogo(CallbackInfo ci) {
        if (Config.Option.TITLEBG.on) ci.cancel();
    }
}
