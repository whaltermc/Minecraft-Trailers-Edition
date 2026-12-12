package com.trailersedition.animation;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class BodyLean {
    private static final BodyLean INSTANCE = new BodyLean();

    private double leanDeg;
    private double lastYaw;
    private double smoothedYawVel;
    private boolean initialized;

    private BodyLean() {}

    public static BodyLean get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        LocalPlayer player = client.player;
        if (player == null || c.animation.bodyLean <= 0.0) {
            leanDeg = 0;
            initialized = false;
            return;
        }
        double yaw = player.getYRot();
        if (!initialized) {
            lastYaw = yaw;
            initialized = true;
        }
        double yawVel = Mth.wrapDegrees((float) (yaw - lastYaw));
        lastYaw = yaw;
        smoothedYawVel = Mth.lerp(0.18, smoothedYawVel, yawVel);
        double target = Math.clamp(-smoothedYawVel * 0.35, -6.0, 6.0) * c.animation.bodyLean;
        leanDeg = Mth.lerp(0.22, leanDeg, target);
    }

    public double leanDegrees() {
        return leanDeg;
    }
}
