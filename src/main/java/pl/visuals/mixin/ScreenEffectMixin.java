package pl.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @ModifyVariable(method = "renderFire", at = @At("HEAD"), argsOnly = true)
    private static PoseStack visuals$lowFire(PoseStack pose) {
        if (Config.Option.LOWFIRE.on) pose.translate(0.0f, -0.25f, 0.0f);
        return pose;
    }

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
    private static void visuals$noWaterOverlay(CallbackInfo ci) {
        if (Config.Option.WATER.on) ci.cancel();
    }
}
