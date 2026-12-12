package com.trailersedition.render;

import com.google.gson.JsonObject;
import com.trailersedition.TrailersEdition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class LetterboxRenderer {
    private LetterboxRenderer() {}

    public static void frame(Minecraft client) {
    }

    public static void draw(GuiGraphics graphics, float partialTick) {
        try {
            double aspect = com.trailersedition.camera.CinematicCamera.get().letterboxAspect();
            if (aspect <= 0.0) return;
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            int contentHeight = (int) Math.round(w / aspect);
            if (contentHeight >= h) return;
            int bar = (h - contentHeight) / 2;
            if (bar <= 0) return;
            graphics.fill(0, 0, w, bar, 0xFF000000);
            graphics.fill(0, h - bar, w, h, 0xFF000000);
        } catch (Throwable t) {
            TrailersEdition.LOGGER.warn("Letterbox disabled: {}", t.toString());
        }
    }
}
