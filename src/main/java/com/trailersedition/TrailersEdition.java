package com.trailersedition;

import com.trailersedition.animation.HandSway;
import com.trailersedition.animation.ImpactEffects;
import com.trailersedition.animation.BodyLean;
import com.trailersedition.atmosphere.GradeController;
import com.trailersedition.camera.CinematicCamera;
import com.trailersedition.command.TrailerCommands;
import com.trailersedition.config.TrailersConfig;
import com.trailersedition.input.Keybinds;
import com.trailersedition.render.LetterboxRenderer;
import com.trailersedition.render.PostEffectManager;
import com.trailersedition.util.Compat;
import com.trailersedition.vfx.AmbientParticles;
import com.trailersedition.vfx.ParticleBudget;
import com.trailersedition.vfx.WeatherFx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TrailersEdition {
    public static final String MOD_ID = "trailers_edition";
    public static final String MOD_NAME = "Trailers Edition";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String NOT_OFFICIAL = "Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.";

    private static boolean initialized;

    private TrailersEdition() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        TrailersConfig.load();
        Keybinds.register();
        Compat.scan();
        PostEffectManager.get().refreshFromConfig();
        LOGGER.info("{} initialized (client-side only). {}", MOD_NAME, NOT_OFFICIAL);
    }

    public static void onClientTick(net.minecraft.client.Minecraft client) {
        TrailersConfig.tickToasts(client);
        CinematicCamera.get().tick(client);
        ParticleBudget.get().tick();
        AmbientParticles.get().tick(client);
        WeatherFx.get().tick(client);
        GradeController.get().tick(client);
        HandSway.get().tick(client);
        ImpactEffects.get().tick(client);
        com.trailersedition.animation.EmoteDirector.get().tick(client);
        PostEffectManager.get().tickAutoDrop(client);
    }

    public static void onFrame(net.minecraft.client.Minecraft client, float partialTick) {
        CinematicCamera.get().apply(client, partialTick);
        LetterboxRenderer.frame(client);
        PostEffectManager.get().frame(client);
    }

    public static void onWorldUnload() {
        CinematicCamera.get().reset();
        PostEffectManager.get().clearEffect();
    }

    public static void registerCommands() {
        TrailerCommands.register();
    }
}
