package pl.visuals.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;


@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "getWaterVision", at = @At("RETURN"), cancellable = true)
    private void visuals$clearWater(CallbackInfoReturnable<Float> cir) {
        if (Config.Option.WATER.on) cir.setReturnValue(1.0f);
    }
}
