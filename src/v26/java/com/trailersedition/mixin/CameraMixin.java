package com.trailersedition.mixin;

import com.trailersedition.camera.CinematicCamera;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void trailers_edition$afterUpdate(DeltaTracker tracker, CallbackInfo ci) {
        CinematicCamera.get().apply(Minecraft.getInstance(),
                tracker.getGameTimeDeltaPartialTick(false));
    }

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void trailers_edition$fov(float partialTick, CallbackInfoReturnable<Float> cir) {
        Double overridden = CinematicCamera.get().fovOverride(cir.getReturnValue());
        if (overridden != null) {
            cir.setReturnValue(overridden.floatValue());
        }
    }
}
