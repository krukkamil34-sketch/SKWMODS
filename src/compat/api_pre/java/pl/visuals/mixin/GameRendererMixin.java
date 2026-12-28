package pl.visuals.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.VisualsMod;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique
    private float visuals$zoom = 1f;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visuals$zoom(CallbackInfoReturnable<Double> cir) {
        // Plynne przejscie zamiast skoku
        visuals$zoom += ((VisualsMod.zooming() ? 4f : 1f) - visuals$zoom) * 0.15f;
        if (Math.abs(visuals$zoom - 1f) > 0.005f) cir.setReturnValue(cir.getReturnValueD() / visuals$zoom);
    }
}
