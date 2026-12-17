package pl.visuals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.Config;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Unique
    private float visuals$crouch;

    // Po pierwszym pushPose, wiec zmiany znikaja razem z popPose tej reki
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void visuals$animate(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                                 @Local(argsOnly = true) InteractionHand hand) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        float time = (System.currentTimeMillis() % 100000) / 1000f;
        int side = hand == InteractionHand.MAIN_HAND ? 1 : -1;
        ItemStack item = player.getItemInHand(hand);

        double speed = player.getDeltaMovement().horizontalDistance();
        if (Config.Option.HANDSWAY.on && speed > 0.03) {
            pose.translate((float) Math.sin(time * 9) * 0.025f * side,
                    (float) Math.abs(Math.cos(time * 9)) * 0.025f, 0f);
        }
        if (Config.Option.SWORDANIM.on && item.is(ItemTags.SWORDS)) {
            pose.translate(0f, (float) Math.sin(time * 2) * 0.012f, 0f);
            pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(time * 2) * 2.5f * side));
        }
        if (Config.Option.EATANIM.on && player.isUsingItem() && player.getUsedItemHand() == hand) {
            ItemUseAnimation use = item.getUseAnimation();
            if (use == ItemUseAnimation.EAT || use == ItemUseAnimation.DRINK) {
                pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(time * 14) * 6f));
            }
        }
        visuals$crouch += ((Config.Option.CROUCHANIM.on && player.isCrouching() ? 1f : 0f) - visuals$crouch) * 0.15f;
        pose.translate(0f, -0.08f * visuals$crouch, 0f);
    }
}
