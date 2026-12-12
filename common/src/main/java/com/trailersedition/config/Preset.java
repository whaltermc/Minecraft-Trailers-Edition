package com.trailersedition.config;

import com.trailersedition.render.QualityTier;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Preset {
    public String name;
    public final TrailersConfig.Camera camera = new TrailersConfig.Camera();
    public final TrailersConfig.Shaders shaders = new TrailersConfig.Shaders();
    public final TrailersConfig.Animation animation = new TrailersConfig.Animation();
    public final TrailersConfig.Vfx vfx = new TrailersConfig.Vfx();
    public final TrailersConfig.Atmosphere atmosphere = new TrailersConfig.Atmosphere();

    public Preset(String name) {
        this.name = name;
    }

    public void applyTo(TrailersConfig config) {
        copy(camera, config.camera);
        copy(shaders, config.shaders);
        copy(animation, config.animation);
        copy(vfx, config.vfx);
        copy(atmosphere, config.atmosphere);
        config.activePreset = name;
        config.save();
    }

    public Map<String, Object> summary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("tier", shaders.tier);
        m.put("letterbox", camera.letterboxAspect);
        m.put("fog", atmosphere.fogStrength);
        m.put("handSway", animation.handSway);
        return m;
    }

    private static void copy(Object from, Object to) {
        try {
            for (java.lang.reflect.Field f : to.getClass().getFields()) {
                f.set(to, f.get(from));
            }
        } catch (IllegalAccessException e) {
            TrailersConfig.get();
        }
    }
}
