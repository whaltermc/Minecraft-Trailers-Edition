package com.trailersedition.camera;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class CinematicCamera {
    private static final CinematicCamera INSTANCE = new CinematicCamera();

    private final CameraPathPlayer pathPlayer = new CameraPathPlayer();
    private double smoothedYaw;
    private double smoothedPitch;
    private Vec3 smoothedPos;
    private boolean smoothed;
    private boolean forcedHideGui;
    private long lastTick;
    private double tickDeltaSeconds = 0.05;

    private CinematicCamera() {}

    public static CinematicCamera get() {
        return INSTANCE;
    }

    public CameraPathPlayer getPathPlayer() {
        return pathPlayer;
    }

    public void reset() {
        smoothed = false;
        if (pathPlayer.isPlaying()) pathPlayer.stop();
    }

    public void tick(Minecraft client) {
        long now = System.nanoTime();
        if (lastTick != 0) {
            tickDeltaSeconds = Math.min(0.25, (now - lastTick) / 1_000_000_000.0);
        }
        lastTick = now;

        TrailersConfig c = TrailersConfig.get();
        //? if >=26.2 {
        /*boolean hudHidden = client.gui.hud.isHidden();
        if (c.camera.enabled && c.camera.hideHud && !hudHidden) {
            client.gui.hud.toggle();
            forcedHideGui = true;
        } else if (forcedHideGui && !c.camera.enabled && hudHidden) {
            client.gui.hud.toggle();
            forcedHideGui = false;
        }
        *///? } else {
        if (c.camera.enabled && c.camera.hideHud && !client.options.hideGui) {
            client.options.hideGui = true;
            forcedHideGui = true;
        } else if (forcedHideGui && !c.camera.enabled) {
            client.options.hideGui = false;
            forcedHideGui = false;
        }
        //? }

        boolean anyOverride = active();
        if (!anyOverride) {
            smoothed = false;
            return;
        }
        float delta = (float) tickDeltaSeconds;
        HandheldShake.get().tick(delta);
        pathPlayer.tick(delta);
        FreecamController.get().tick(client, delta);
    }

    public boolean active() {
        TrailersConfig c = TrailersConfig.get();
        return c.camera.enabled || pathPlayer.isPlaying() || FreecamController.get().isActive();
    }

    public boolean hideHud() {
        return TrailersConfig.get().camera.enabled && TrailersConfig.get().camera.hideHud;
    }

    public double letterboxAspect() {
        TrailersConfig c = TrailersConfig.get();
        return c.camera.enabled ? c.camera.letterboxAspect : 0.0;
    }

    public void apply(Minecraft client, float partialTick) {
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null) return;
        Keyframe pose = currentPose(client, partialTick);
        if (pose == null) return;
        camera.setRotation(pose.yaw, pose.pitch);
        camera.setPosition(pose.x, pose.y, pose.z);
    }

    public Keyframe currentPose(Minecraft client, float partialTick) {
        TrailersConfig c = TrailersConfig.get();
        if (!active()) return null;

        Keyframe pose;
        if (pathPlayer.isPlaying()) {
            pose = pathPlayer.currentPose(client, true);
        } else if (FreecamController.get().isActive()) {
            var cam = client.gameRenderer.getMainCamera();
            pose = new Keyframe(
                    FreecamController.get().position().x,
                    FreecamController.get().position().y,
                    FreecamController.get().position().z,
                    cam.yRot(), cam.xRot(), 0f, 1f);
        } else if (c.camera.enabled && client.player != null) {
            pose = new Keyframe(
                    client.player.getX(), client.player.getEyeY(), client.player.getZ(),
                    client.player.getYRot(), client.player.getXRot(), 0f,
                    (float) c.camera.fovMultiplier);
        } else {
            return null;
        }

        double yaw = pose.yaw;
        double pitch = pose.pitch;
        Vec3 pos = new Vec3(pose.x, pose.y, pose.z);
        if (c.camera.enabled && !pathPlayer.isPlaying() && !FreecamController.get().isActive()) {
            if (!smoothed) {
                smoothedYaw = yaw;
                smoothedPitch = pitch;
                smoothedPos = pos;
                smoothed = true;
            }
            double k = 1.0 - Math.pow(1.0 - Math.clamp(c.camera.damping, 0.0, 0.99), tickDeltaSeconds * 60.0);
            yaw = smoothAngle(smoothedYaw, yaw, k);
            pitch = Mth.lerp(k, smoothedPitch, pitch);
            pos = smoothedPos.lerp(pos, k);
            smoothedYaw = yaw;
            smoothedPitch = pitch;
            smoothedPos = pos;
        }

        double[] y = {yaw};
        double[] p = {pitch};
        double[] r = {pose.roll};
        double[] bob = {0.0};
        double shakeIntensity = c.camera.handheldShake;
        if (shakeIntensity > 0) {
            HandheldShake.get().apply(shakeIntensity * 4.0, y, p, r, bob);
        }
        com.trailersedition.animation.ImpactEffects impact = com.trailersedition.animation.ImpactEffects.get();
        if (impact.active()) {
            y[0] += impact.yawShake();
            p[0] += impact.pitchShake();
        }

        return new Keyframe(pos.x, pos.y + bob[0], pos.z,
                (float) y[0], (float) Math.clamp(p[0], -90.0, 90.0), (float) r[0], pose.fovMultiplier);
    }

    public Double fovOverride(double fovDegrees) {
        TrailersConfig c = TrailersConfig.get();
        if (!active()) return null;
        double mult = c.camera.fovMultiplier;
        if (pathPlayer.isPlaying()) {
            Keyframe pose = pathPlayer.currentPose(client(), true);
            if (pose != null) mult = pose.fovMultiplier;
        }
        return fovDegrees * mult;
    }

    private static Minecraft client() {
        return Minecraft.getInstance();
    }

    private static double smoothAngle(double from, double to, double k) {
        double delta = Mth.wrapDegrees((float) (to - from));
        return from + delta * k;
    }
}
