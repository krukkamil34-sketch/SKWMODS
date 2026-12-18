package pl.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.FreeLook;

@Mixin(Entity.class)
public class FreeLookTurnMixin {
    // Ruch myszy trafia do kamery zamiast do postaci
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void visuals$freelook(double yaw, double pitch, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if ((Object) this == mc.player && FreeLook.engaged(mc)) {
            FreeLook.turn(yaw, pitch);
            ci.cancel();
        }
    }
}
