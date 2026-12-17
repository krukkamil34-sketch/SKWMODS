package pl.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.Config;

@Mixin(Entity.class)
public class OutlineColorMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void visuals$rainbow(CallbackInfoReturnable<Integer> cir) {
        if (Config.Option.OUTLINE.on && (Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(Mth.hsvToRgb((System.currentTimeMillis() % 3000) / 3000f, 0.8f, 1f));
        }
    }
}
