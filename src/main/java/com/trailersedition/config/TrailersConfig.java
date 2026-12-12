package com.trailersedition.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.trailersedition.TrailersEdition;
import com.trailersedition.render.QualityTier;
import net.minecraft.client.Minecraft;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TrailersConfig {
    private static final Gson GSON = new Gson();
    private static final TrailersConfig INSTANCE = new TrailersConfig();

    public final Camera camera = new Camera();
    public final Shaders shaders = new Shaders();
    public final Animation animation = new Animation();
    public final Vfx vfx = new Vfx();
    public final Atmosphere atmosphere = new Atmosphere();
    public final Performance performance = new Performance();
    public String activePreset = "vanilla_plus";

    private final Deque<PendingToast> toastQueue = new ArrayDeque<>();

    public static TrailersConfig get() {
        return INSTANCE;
    }

    public static class Camera {
        public boolean enabled = true;
        public double letterboxAspect = 2.39;
        public boolean hideHud = true;
        public double fovMultiplier = 1.0;
        public double damping = 0.72;
        public double maxRollDegrees = 0.0;
        public double handheldShake = 0.0;
        public double smoothing = 0.25;
    }

    public static class Shaders {
        public boolean enabled = true;
        public String tier = QualityTier.CINEMATIC.name();
        public Map<String, Boolean> passes = defaultPasses();

        public QualityTier tier() {
            return QualityTier.byName(tier);
        }

        public boolean passEnabled(String pass) {
            return passes.getOrDefault(pass, true);
        }
    }

    public static class Animation {
        public double handSway = 0.6;
        public double bodyLean = 0.6;
        public double impactShake = 0.6;
        public double sprintFovEase = 0.6;
        public double underwaterBob = 0.5;
        public boolean emotes = true;
    }

    public static class Vfx {
        public boolean enabled = true;
        public int particleBudget = 400;
        public double cullDistance = 64.0;
        public double dustMotes = 0.8;
        public double fireflies = 0.7;
        public double weatherSoften = 0.6;
        public double impactParticles = 0.9;
        public double glowBoost = 0.7;
    }

    public static class Atmosphere {
        public boolean enabled = true;
        public boolean goldenHour = true;
        public boolean blueHour = true;
        public double fogStrength = 0.65;
        public double sunGlow = 0.8;
        public double skyGradient = 0.7;
    }

    public static class Performance {
        public boolean autoTierDrop = true;
        public boolean detectConflicts = true;
    }

    private static Map<String, Boolean> defaultPasses() {
        Map<String, Boolean> m = new LinkedHashMap<>();
        for (String p : new String[]{"grade", "vignette", "bloom", "fog", "god_rays",
                "ambient_occlusion", "depth_of_field", "motion_blur", "lens", "film_grain"}) {
            m.put(p, true);
        }
        return m;
    }

    public static Path configFile() {
        return Path.of("config", TrailersEdition.MOD_ID + ".json");
    }

    public static Path pathsDir() {
        return Path.of("config", TrailersEdition.MOD_ID, "paths");
    }

    public void save() {
        try {
            Path file = configFile();
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.add("camera", GSON.toJsonTree(camera));
            root.add("shaders", GSON.toJsonTree(shaders));
            root.add("animation", GSON.toJsonTree(animation));
            root.add("vfx", GSON.toJsonTree(vfx));
            root.add("atmosphere", GSON.toJsonTree(atmosphere));
            root.add("performance", GSON.toJsonTree(performance));
            root.addProperty("active_preset", activePreset);
            Files.writeString(file, GSON.toJson(root));
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to save config", e);
        }
    }

    public static TrailersConfig load() {
        try {
            Path file = configFile();
            if (Files.exists(file)) {
                JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
                readInto(root, "camera", INSTANCE.camera);
                readInto(root, "shaders", INSTANCE.shaders);
                readInto(root, "animation", INSTANCE.animation);
                readInto(root, "vfx", INSTANCE.vfx);
                readInto(root, "atmosphere", INSTANCE.atmosphere);
                readInto(root, "performance", INSTANCE.performance);
                if (root.has("active_preset")) INSTANCE.activePreset = root.get("active_preset").getAsString();
            }
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to load config, using defaults", e);
        }
        return INSTANCE;
    }

    private static void readInto(JsonObject root, String section, Object target) {
        if (root.has(section)) {
            JsonObject obj = root.getAsJsonObject(section);
            JsonObject current = GSON.toJsonTree(target).getAsJsonObject();
            for (String key : obj.keySet()) {
                if (current.has(key)) {
                    current.add(key, obj.get(key));
                }
            }
            Object merged = GSON.fromJson(current, target.getClass());
            copyFields(merged, target);
        }
    }

    private static void copyFields(Object from, Object to) {
        JsonObject json = GSON.toJsonTree(from).getAsJsonObject();
        JsonObject live = GSON.toJsonTree(to).getAsJsonObject();
        for (String key : json.keySet()) {
            live.add(key, json.get(key));
        }
        Object replaced = GSON.fromJson(live, to.getClass());
        if (replaced != null && to.getClass().isInstance(replaced)) {
            // gson round trip keeps the same field set; write back through reflection on public fields
            for (java.lang.reflect.Field f : to.getClass().getFields()) {
                try {
                    f.set(to, f.get(replaced));
                } catch (IllegalAccessException ignored) {}
            }
        }
    }

    public void queueToast(String message, boolean warn) {
        toastQueue.add(new PendingToast(message, warn));
    }

    public static void tickToasts(Minecraft client) {
        PendingToast t;
        while ((t = INSTANCE.toastQueue.poll()) != null) {
            if (t.warn) Toasts.warn(client, t.message);
            else Toasts.info(client, t.message);
        }
    }

    private record PendingToast(String message, boolean warn) {}
}
