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
import net.minecraft.resources.Identifier;

public final class Keybinds {
    public static final KeyMapping CINEMATIC = mapping("key.trailers_edition.cinematic", InputConstants.KEY_F8);
    public static final KeyMapping CONFIG = mapping("key.trailers_edition.config", InputConstants.KEY_F9);
    public static final KeyMapping SHADERS = mapping("key.trailers_edition.shaders", InputConstants.KEY_F10);
    public static final KeyMapping RECORD_POINT = mapping("key.trailers_edition.record_point", InputConstants.KEY_ADD);
    public static final KeyMapping PLAY_STOP = mapping("key.trailers_edition.play_stop", InputConstants.KEY_NUMPADENTER);
    public static final KeyMapping FREECAM = mapping("key.trailers_edition.freecam", InputConstants.KEY_NUMPAD0);

    public static final KeyMapping[] ALL = {CINEMATIC, CONFIG, SHADERS, RECORD_POINT, PLAY_STOP, FREECAM};

    private Keybinds() {}

    private static KeyMapping mapping(String name, int key) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, key,
                new KeyMapping.Category(Identifier.fromNamespaceAndPath(TrailersEdition.MOD_ID, "main")));
    }

    public static void register() {
        TrailersEdition.LOGGER.debug("Keybinds created; loader registration handled by platform entrypoint");
    }

    public static void registerFabric(java.util.function.Consumer<KeyMapping> registrar) {
        for (KeyMapping mapping : ALL) registrar.accept(mapping);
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
