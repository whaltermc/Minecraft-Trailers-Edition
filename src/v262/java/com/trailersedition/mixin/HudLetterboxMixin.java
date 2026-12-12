package com.trailersedition.mixin;

import com.trailersedition.render.LetterboxRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudLetterboxMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void trailers_edition$letterbox(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        LetterboxRenderer.draw(graphics, 0.0f);
    }
}
