package com.trailersedition.mixin;

import com.trailersedition.render.LetterboxRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiExtractLetterboxMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void trailers_edition$letterbox(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        LetterboxRenderer.draw(graphics, 0.0f);
    }
}
