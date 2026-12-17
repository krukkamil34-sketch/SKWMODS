package pl.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.Config;

@Mixin(Minecraft.class)
public class OutlineMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void visuals$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Config.Option.OUTLINE.on && entity == Minecraft.getInstance().player) cir.setReturnValue(true);
    }
}
