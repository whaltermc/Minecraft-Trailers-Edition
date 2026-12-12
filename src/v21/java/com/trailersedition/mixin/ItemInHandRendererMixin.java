package com.trailersedition.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.trailersedition.animation.HandSway;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), require = 0)
    private void trailers_edition$handSway(float partialTick, PoseStack poseStack,
                                           SubmitNodeCollector submitNodeCollector, LocalPlayer player,
                                           int packedLight, CallbackInfo ci) {
        try {
            HandSway sway = HandSway.get();
            if (sway.rollDegrees() == 0 && sway.offsetX() == 0 && sway.offsetY() == 0) return;
            poseStack.translate(sway.offsetX(), sway.offsetY(), 0);
            poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) sway.rollDegrees()));
        } catch (Throwable ignored) {
        }
    }
}
