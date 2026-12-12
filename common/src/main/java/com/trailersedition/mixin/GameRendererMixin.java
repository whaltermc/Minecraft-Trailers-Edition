package com.trailersedition.mixin;

import com.trailersedition.camera.CinematicCamera;
import com.trailersedition.render.LetterboxRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void trailers_edition$fov(Camera camera, float partialTick, boolean useFovSetting,
                                      CallbackInfoReturnable<Double> cir) {
        Double overridden = CinematicCamera.get().fovOverride(cir.getReturnValue());
        if (overridden != null) {
            cir.setReturnValue(overridden);
        }
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void trailers_edition$letterbox(net.minecraft.client.gui.GuiGraphics graphics,
                                            float partialTick, long nanoTime, CallbackInfo ci) {
        LetterboxRenderer.draw(graphics, partialTick);
    }
}
