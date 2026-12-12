package com.trailersedition.camera;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.trailersedition.TrailersEdition;

import java.util.ArrayList;
import java.util.List;

public final class CameraPath {
    private final List<Keyframe> keyframes = new ArrayList<>();

    public List<Keyframe> keyframes() {
        return keyframes;
    }

    public int size() {
        return keyframes.size();
    }

    public void add(Keyframe kf) {
        keyframes.add(kf);
    }

    public void remove(int index) {
        if (index >= 0 && index < keyframes.size()) keyframes.remove(index);
    }

    public void clear() {
        keyframes.clear();
    }

    public boolean isEmpty() {
        return keyframes.isEmpty();
    }

    public Keyframe sample(double time, boolean loop, boolean smooth) {
        int n = keyframes.size();
        if (n == 0) return null;
        if (n == 1) return keyframes.get(0);
        double u = loop ? ((time % 1.0) + 1.0) % 1.0 : Math.min(Math.max(time, 0.0), 1.0);
        double scaled = u * (n - 1);
        int i = (int) Math.floor(scaled);
        if (i >= n - 1) i = n - 2;
        double t = scaled - i;
        if (!smooth) {
            return Keyframe.lerp(keyframes.get(i), keyframes.get(i + 1), t);
        }
        Keyframe p0 = keyframes.get(loop ? Math.floorMod(i - 1, n) : Math.max(0, i - 1));
        Keyframe p1 = keyframes.get(i);
        Keyframe p2 = keyframes.get(i + 1);
        Keyframe p3 = keyframes.get(loop ? (i + 2) % n : Math.min(n - 1, i + 2));
        return Keyframe.catmullRom(p0, p1, p2, p3, t);
    }

    public JsonObject toJson() {
        JsonObject root = new JsonObject();
        JsonArray arr = new JsonArray();
        for (Keyframe kf : keyframes) arr.add(kf.toJson());
        root.add("keyframes", arr);
        root.addProperty("interpolation", "catmull_rom");
        return root;
    }

    public static CameraPath fromJson(JsonObject root) {
        CameraPath path = new CameraPath();
        if (root.has("keyframes")) {
            JsonArray arr = root.getAsJsonArray("keyframes");
            arr.forEach(e -> path.add(Keyframe.fromJson(e.getAsJsonObject())));
        }
        return path;
    }

    public boolean save(String name) {
        try {
            var dir = com.trailersedition.config.TrailersConfig.pathsDir();
            java.nio.file.Files.createDirectories(dir);
            java.nio.file.Files.writeString(dir.resolve(name + ".json"), toJson().toString());
            return true;
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to save path {}", name, e);
            return false;
        }
    }

    public static CameraPath load(String name) {
        try {
            var file = com.trailersedition.config.TrailersConfig.pathsDir().resolve(name + ".json");
            if (!java.nio.file.Files.exists(file)) return null;
            JsonObject root = com.trailersedition.config.Toasts.gson()
                    .fromJson(java.nio.file.Files.readString(file), JsonObject.class);
            return fromJson(root);
        } catch (Exception e) {
            TrailersEdition.LOGGER.error("Failed to load path {}", name, e);
            return null;
        }
    }
}
