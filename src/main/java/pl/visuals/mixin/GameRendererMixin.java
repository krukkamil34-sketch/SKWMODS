package pl.visuals.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.VisualsMod;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visuals$zoom(CallbackInfoReturnable<Float> cir) {
        if (VisualsMod.zooming()) cir.setReturnValue(cir.getReturnValueF() / 4.0f);
    }
}
