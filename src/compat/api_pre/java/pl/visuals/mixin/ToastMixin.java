package pl.visuals.mixin;

import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Fancy;

@Mixin(ToastComponent.class)
public class ToastMixin {
    @Inject(method = "addToast", at = @At("HEAD"))
    private void visuals$advancement(Toast toast, CallbackInfo ci) {
        if (toast instanceof AdvancementToast) Fancy.advancement();
    }
}
