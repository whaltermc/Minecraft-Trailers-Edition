package com.trailersedition.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.trailersedition.TrailersEdition;
import com.trailersedition.camera.CinematicCamera;
import com.trailersedition.camera.FreecamController;
import com.trailersedition.camera.CameraPathPlayer;
import com.trailersedition.config.ConfigScreen;
import com.trailersedition.config.TrailersConfig;
import com.trailersedition.render.PostEffectManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class Keybinds {
    public static final String CATEGORY = "key.categories.trailers_edition";

    public static final KeyMapping CINEMATIC = new KeyMapping(
            "key.trailers_edition.cinematic", InputConstants.Type.KEYSYM, InputConstants.KEY_F8, CATEGORY);
    public static final KeyMapping CONFIG = new KeyMapping(
            "key.trailers_edition.config", InputConstants.Type.KEYSYM, InputConstants.KEY_F9, CATEGORY);
    public static final KeyMapping SHADERS = new KeyMapping(
            "key.trailers_edition.shaders", InputConstants.Type.KEYSYM, InputConstants.KEY_F10, CATEGORY);
    public static final KeyMapping RECORD_POINT = new KeyMapping(
            "key.trailers_edition.record_point", InputConstants.Type.KEYSYM, InputConstants.KEY_ADD, CATEGORY);
    public static final KeyMapping PLAY_STOP = new KeyMapping(
            "key.trailers_edition.play_stop", InputConstants.Type.KEYSYM, InputConstants.KEY_NUMPADENTER, CATEGORY);
    public static final KeyMapping FREECAM = new KeyMapping(
            "key.trailers_edition.freecam", InputConstants.Type.KEYSYM, InputConstants.KEY_NUMPAD0, CATEGORY);

    private Keybinds() {}

    public static void register() {
        TrailersEdition.LOGGER.debug("Keybinds created; loader registration handled by platform entrypoint");
    }

    public static void registerNeoForge(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(CINEMATIC);
        event.register(CONFIG);
        event.register(SHADERS);
        event.register(RECORD_POINT);
        event.register(PLAY_STOP);
        event.register(FREECAM);
    }

    public static void registerFabric(java.util.function.Consumer<KeyMapping> registrar) {
        registrar.accept(CINEMATIC);
        registrar.accept(CONFIG);
        registrar.accept(SHADERS);
        registrar.accept(RECORD_POINT);
        registrar.accept(PLAY_STOP);
        registrar.accept(FREECAM);
    }

    public static void pollKeybinds(Minecraft client) {
        while (CINEMATIC.consumeClick()) toggleCinematic(client);
        while (CONFIG.consumeClick()) openConfig(client);
        while (SHADERS.consumeClick()) toggleShaders(client);
        while (RECORD_POINT.consumeClick()) recordPoint(client);
        while (PLAY_STOP.consumeClick()) togglePlayback(client);
        while (FREECAM.consumeClick()) toggleFreecam(client);
    }

    private static void toggleCinematic(Minecraft client) {
        TrailersConfig.get().camera.enabled = !TrailersConfig.get().camera.enabled;
        TrailersConfig.get().queueToast("Cinematic mode "
                + (TrailersConfig.get().camera.enabled ? "on" : "off"), false);
    }

    private static void openConfig(Minecraft client) {
        client.setScreen(new ConfigScreen(null));
    }

    private static void toggleShaders(Minecraft client) {
        TrailersConfig.get().shaders.enabled = !TrailersConfig.get().shaders.enabled;
        PostEffectManager.get().refreshFromConfig();
        TrailersConfig.get().queueToast("Post effects "
                + (TrailersConfig.get().shaders.enabled ? "on" : "off"), false);
    }

    private static void recordPoint(Minecraft client) {
        CinematicCamera.get().getPathPlayer().addKeyframeFromCamera(client);
    }

    private static void togglePlayback(Minecraft client) {
        CameraPathPlayer player = CinematicCamera.get().getPathPlayer();
        if (player.isPlaying()) player.stop();
        else player.play(1.0, false);
    }

    private static void toggleFreecam(Minecraft client) {
        FreecamController.get().toggle(client);
    }
}
