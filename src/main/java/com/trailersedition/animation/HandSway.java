package com.trailersedition.animation;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class HandSway {
    private static final HandSway INSTANCE = new HandSway();

    private double swayX;
    private double swayY;
    private double rollDeg;
    private double lastYaw;
    private double lastPitch;
    private double smoothedYawVel;
    private double smoothedPitchVel;
    private boolean initialized;

    private HandSway() {}

    public static HandSway get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        double intensity = c.animation.handSway;
        LocalPlayer player = client.player;
        if (player == null || intensity <= 0.0) {
            swayX = 0;
            swayY = 0;
            rollDeg = 0;
            initialized = false;
            return;
        }
        double yaw = player.getYRot();
        double pitch = player.getXRot();
        if (!initialized) {
            lastYaw = yaw;
            lastPitch = pitch;
            initialized = true;
        }
        double yawVel = Mth.wrapDegrees((float) (yaw - lastYaw));
        double pitchVel = pitch - lastPitch;
        lastYaw = yaw;
        lastPitch = pitch;

        smoothedYawVel = Mth.lerp(0.25, smoothedYawVel, yawVel);
        smoothedPitchVel = Mth.lerp(0.25, smoothedPitchVel, pitchVel);

        double sprintBoost = player.isSprinting() ? 1.6 : 1.0;
        double airBoost = player.onGround() ? 1.0 : 1.8;

        swayX = Math.clamp(-smoothedYawVel * 0.0016 * intensity * sprintBoost * airBoost, -0.06, 0.06);
        swayY = Math.clamp(smoothedPitchVel * 0.0012 * intensity * airBoost, -0.05, 0.05);
        swayY += Math.sin(player.tickCount * 0.35) * 0.004 * intensity;
        rollDeg = Math.clamp(smoothedYawVel * 0.18 * intensity, -2.5, 2.5);
    }

    public double offsetX() {
        return swayX;
    }

    public double offsetY() {
        return swayY;
    }

    public double rollDegrees() {
        return rollDeg;
    }
}
