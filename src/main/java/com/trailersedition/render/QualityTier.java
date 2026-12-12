package com.trailersedition.render;

public enum QualityTier {
    LOW("Low", 0),
    MEDIUM("Medium", 1),
    HIGH("High", 2),
    CINEMATIC("Cinematic", 3);

    public final String label;
    public final int level;

    QualityTier(String label, int level) {
        this.label = label;
        this.level = level;
    }

    public boolean supports(Feature feature) {
        return level >= feature.minLevel;
    }

    public static QualityTier byName(String name) {
        for (QualityTier t : values()) if (t.name().equalsIgnoreCase(name)) return t;
        return HIGH;
    }

    public enum Feature {
        GRADE(0),
        VIGNETTE(0),
        LIGHT_BLOOM(0),
        FOG(1),
        GOD_RAYS(1),
        AMBIENT_OCCLUSION(2),
        DEPTH_OF_FIELD(2),
        MOTION_BLUR(2),
        LENS_FLARE(2),
        FILM_GRAIN(3);

        public final int minLevel;

        Feature(int minLevel) {
            this.minLevel = minLevel;
        }
    }
}
