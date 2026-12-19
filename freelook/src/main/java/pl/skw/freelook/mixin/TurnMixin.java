package pl.skw.freelook.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.skw.freelook.FreeLook;

@Mixin(Entity.class)
public class TurnMixin {
    // Ruch myszy trafia do kamery zamiast do postaci
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void freelook$turn(double yaw, double pitch, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if ((Object) this == mc.player && FreeLook.engaged(mc)) {
            FreeLook.turn(yaw, pitch);
            ci.cancel();
        }
    }
}
