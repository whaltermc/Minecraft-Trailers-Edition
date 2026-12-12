package com.trailersedition.mixin;

import com.trailersedition.camera.CinematicCamera;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Inject(method = "setup", at = @At("TAIL"), require = 0)
    private void trailers_edition$afterSetup(Level level, Entity entity, boolean detached, boolean mirror,
                                             float partialTick, CallbackInfo ci) {
        CinematicCamera.get().apply(net.minecraft.client.Minecraft.getInstance(), partialTick);
    }
}
