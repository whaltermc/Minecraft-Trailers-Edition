package com.trailersedition.camera;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class HandheldShake {
    private static final HandheldShake INSTANCE = new HandheldShake();
    private double time;

    private HandheldShake() {}

    public static HandheldShake get() {
        return INSTANCE;
    }

    public void tick(float deltaSeconds) {
        time += deltaSeconds;
    }

    public double yawOffset() {
        return noise(time * 1.7, 3.1) * 0.9;
    }

    public double pitchOffset() {
        return noise(time * 1.3, 7.7) * 0.7;
    }

    public double rollOffset() {
        return noise(time * 0.9, 12.3) * 0.35;
    }

    public double bobOffset() {
        return Math.sin(time * 2.1) * 0.035;
    }

    public void apply(double intensity, double[] yaw, double[] pitch, double[] roll, double[] bob) {
        if (intensity <= 0.0) return;
        yaw[0] += yawOffset() * intensity;
        pitch[0] += pitchOffset() * intensity;
        roll[0] += rollOffset() * intensity;
        bob[0] += bobOffset() * intensity;
    }

    private static double noise(double x, double seed) {
        return (Mth.sin((float) (x + seed)) * 0.5 + Mth.sin((float) (x * 2.37 + seed * 1.9)) * 0.3
                + Mth.sin((float) (x * 4.71 + seed * 3.3)) * 0.2) * 0.33;
    }
}
