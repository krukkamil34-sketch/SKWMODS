package pl.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Effects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;


@Mixin(ClientPacketListener.class)
public class PacketMixin {
    // TAIL: wykonuje sie tylko na watku gry
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void visuals$totem(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (packet.getEventId() == 35 && mc.level != null && packet.getEntity(mc.level) == mc.player) {
            Effects.totemPopped();
        }
    }
}
