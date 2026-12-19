package pl.skw.freelook.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.skw.freelook.FreeLook;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    // Zaraz po ustawieniu rotacji, wiec trzecia osoba obraca sie wokol postaci
    @Inject(method = {"setup", "update"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0, shift = At.Shift.AFTER))
    private void freelook$camera(CallbackInfo ci) {
        if (FreeLook.engaged(Minecraft.getInstance())) setRotation(FreeLook.yaw(), FreeLook.pitch());
    }
}
