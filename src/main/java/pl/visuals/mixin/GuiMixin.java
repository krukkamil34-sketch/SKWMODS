package pl.visuals.mixin;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void visuals$hideCrosshair(CallbackInfo ci) {
        if (Config.Option.CROSSHAIR.on) ci.cancel();
    }

    // Przy "Item Name Background" nazwe rysuje mod; require = 0, bo nazwa metody mogla sie zmienic miedzy wersjami
    @Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true, require = 0)
    private void visuals$hideVanillaName(CallbackInfo ci) {
        if (Config.Option.NAMEBG.on) ci.cancel();
    }
}
