package com.trailersedition.camera;

import com.trailersedition.TrailersEdition;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class CameraPathPlayer {
    private CameraPath path = new CameraPath();
    private boolean playing;
    private double speed = 1.0;
    private boolean loop;
    private double playhead;
    private double durationSeconds = 10.0;

    public CameraPath path() {
        return path;
    }

    public boolean isPlaying() {
        return playing;
    }

    public void setPath(CameraPath p) {
        this.path = p != null ? p : new CameraPath();
        this.playing = false;
        this.playhead = 0.0;
    }

    public void play(double speed, boolean loop) {
        if (path.size() < 2) {
            TrailersEdition.LOGGER.info("Path needs at least 2 keyframes to play");
            return;
        }
        this.speed = Math.max(0.1, speed);
        this.loop = loop;
        this.playing = true;
        this.playhead = 0.0;
    }

    public void stop() {
        this.playing = false;
        this.playhead = 0.0;
    }

    public void tick(float deltaSeconds) {
        if (!playing) return;
        playhead += deltaSeconds * speed / durationSeconds;
        if (playhead >= 1.0) {
            if (loop) playhead %= 1.0;
            else {
                playing = false;
                playhead = 0.0;
            }
        }
    }

    public Keyframe currentPose(Minecraft client, boolean smooth) {
        Keyframe base = path.sample(playhead, loop, smooth);
        if (base == null && client.player != null) {
            return new Keyframe(
                    client.player.getX(), client.player.getEyeY(), client.player.getZ(),
                    client.player.getYRot(), client.player.getXRot(), 0f, 1f);
        }
        return base;
    }

    public void addKeyframeFromCamera(Minecraft client) {
        var camera = client.gameRenderer.getMainCamera();
        var pos = camera.getPosition();
        addKeyframe(new Keyframe(
                pos.x, pos.y, pos.z,
                camera.getYRot(), camera.getXRot(), 0f,
                (float) com.trailersedition.config.TrailersConfig.get().camera.fovMultiplier));
    }

    public void addKeyframe(Keyframe kf) {
        path.add(kf);
    }

    public boolean save(String name) {
        return path.save(name);
    }

    public boolean load(String name) {
        CameraPath loaded = CameraPath.load(name);
        if (loaded == null || loaded.isEmpty()) return false;
        setPath(loaded);
        return true;
    }

    public double progress() {
        return Mth.clamp(playhead, 0.0, 1.0);
    }
}
