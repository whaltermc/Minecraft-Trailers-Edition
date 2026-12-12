package com.trailersedition.config;

import com.google.gson.JsonObject;
import com.trailersedition.TrailersEdition;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PresetManager {
    private static final List<String> BUILT_INS = List.of(
            "epic_adventure", "cozy_dawn", "deep_dark", "nether_fury", "ocean_calm", "vanilla_plus");

    private PresetManager() {}

    public static List<String> available() {
        List<String> names = new ArrayList<>(BUILT_INS);
        try (var stream = Files.list(Toasts.configDir().resolve("presets"))) {
            stream.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5))
                    .forEach(names::add);
        } catch (Exception ignored) {}
        return names;
    }

    public static boolean apply(String name) {
        Optional<JsonObject> json = load(name);
        if (json.isEmpty()) return false;
        Preset preset = new Preset(name);
        fillFromJson(preset, json.get());
        preset.applyTo(TrailersConfig.get());
        TrailersEdition.LOGGER.info("Applied preset {}", name);
        return true;
    }

    public static boolean exportActive(String name) {
        try {
            Path dir = Toasts.configDir().resolve("presets");
            Files.createDirectories(dir);
            TrailersConfig c = TrailersConfig.get();
            Preset snapshot = new Preset(name);
            copySection(c.camera, snapshot.camera);
            copySection(c.shaders, snapshot.shaders);
            copySection(c.animation, snapshot.animation);
            copySection(c.vfx, snapshot.vfx);
            copySection(c.atmosphere, snapshot.atmosphere);
            Files.writeString(dir.resolve(name + ".json"), Toasts.gson().toJson(snapshot));
            return true;
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to export preset {}", name, e);
            return false;
        }
    }

    private static Optional<JsonObject> load(String name) {
        Path user = Toasts.configDir().resolve("presets").resolve(name + ".json");
        try {
            if (Files.exists(user)) {
                return Optional.of(Toasts.gson().fromJson(Files.readString(user), JsonObject.class));
            }
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to read preset {}", name, e);
            return Optional.empty();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TrailersEdition.MOD_ID, "presets/" + name + ".json");
        try (InputStream in = PresetManager.class.getResourceAsStream("/assets/" + id.getNamespace() + "/" + id.getPath())) {
            if (in == null) return Optional.empty();
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return Optional.of(Toasts.gson().fromJson(text, JsonObject.class));
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to read built-in preset {}", name, e);
            return Optional.empty();
        }
    }

    private static void fillFromJson(Preset preset, JsonObject root) {
        overlay(root, "camera", preset.camera);
        overlay(root, "shaders", preset.shaders);
        overlay(root, "animation", preset.animation);
        overlay(root, "vfx", preset.vfx);
        overlay(root, "atmosphere", preset.atmosphere);
    }

    private static void overlay(JsonObject root, String section, Object target) {
        if (!root.has(section)) return;
        JsonObject stored = root.getAsJsonObject(section);
        JsonObject defaults = Toasts.gson().toJsonTree(target).getAsJsonObject();
        for (String key : stored.keySet()) {
            if (defaults.has(key)) {
                defaults.add(key, stored.get(key));
            }
        }
        Object merged = Toasts.gson().fromJson(defaults, target.getClass());
        try {
            for (java.lang.reflect.Field f : target.getClass().getFields()) {
                f.set(target, f.get(merged));
            }
        } catch (IllegalAccessException e) {
            TrailersEdition.LOGGER.warn("Could not apply preset section {}", section);
        }
    }

    private static void copySection(Object from, Object to) {
        try {
            for (java.lang.reflect.Field f : to.getClass().getFields()) {
                f.set(to, f.get(from));
            }
        } catch (IllegalAccessException ignored) {}
    }
}
