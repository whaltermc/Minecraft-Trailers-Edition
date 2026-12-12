package com.trailersedition.mixin;

import com.trailersedition.render.PostEffectManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererPostMixin {

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void trailers_edition$requestChain(DeltaTracker tracker, CallbackInfo ci) {
        try {
            var chain = PostEffectManager.get().chainId();
            if (chain == null) return;
            var requested = ((GameRenderer) (Object) this).getRequestedPostEffects();
            if (requested != null && !requested.contains(chain)) {
                requested.add(chain);
            }
        } catch (Throwable ignored) {
        }
    }
}
