package pl.visuals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;

@Mixin(GameRenderer.class)
public class CameraMixin {
    @Unique
    private float visuals$roll;

    @Inject(method = "bobHurt", at = @At("HEAD"))
    private void visuals$tilt(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        Minecraft mc = Minecraft.getInstance();
        float target = 0f;
        if (Config.Option.CAMERA.on && mc.screen == null) {
            if (mc.options.keyLeft.isDown()) target -= 2.5f;
            if (mc.options.keyRight.isDown()) target += 2.5f;
        }
        visuals$roll += (target - visuals$roll) * 0.08f;
        if (Math.abs(visuals$roll) > 0.01f) pose.mulPose(Axis.ZP.rotationDegrees(visuals$roll));
    }
}
