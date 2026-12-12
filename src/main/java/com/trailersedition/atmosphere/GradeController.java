package com.trailersedition.atmosphere;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class GradeController {
    private static final GradeController INSTANCE = new GradeController();

    private String chainSuffix = "";

    private GradeController() {}

    public static GradeController get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        if (!c.atmosphere.enabled || client.level == null) {
            chainSuffix = "";
            return;
        }
        long dayTime = client.level.getDayTime() % 24000L;
        boolean golden = c.atmosphere.goldenHour && (inRange(dayTime, 23200, 24600) || inRange(dayTime, 12000, 13000));
        boolean blue = c.atmosphere.blueHour && (inRange(dayTime, 13000, 14000) || inRange(dayTime, 22400, 23200));
        if (golden) chainSuffix = "_golden";
        else if (blue) chainSuffix = "_blue";
        else chainSuffix = "";
    }

    public String chainSuffix() {
        return chainSuffix;
    }

    public double sunGlowFactor(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        if (!c.atmosphere.enabled || client.level == null) return 0.0;
        long dayTime = client.level.getDayTime() % 24000L;
        double dayFrac = dayTime / 24000.0;
        double horizonDist = Math.min(dayFrac, 1.0 - dayFrac);
        double horizonProximity = 1.0 - Math.min(1.0, horizonDist * 4.0);
        return Math.max(0.0, horizonProximity) * c.atmosphere.sunGlow;
    }

    private static boolean inRange(long t, int from, int to) {
        return t >= from && t <= to;
    }
}
