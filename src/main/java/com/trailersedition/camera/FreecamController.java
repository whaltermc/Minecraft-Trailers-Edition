package com.trailersedition.camera;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class FreecamController {
    private static final FreecamController INSTANCE = new FreecamController();

    private boolean active;
    private Vec3 rigPos = Vec3.ZERO;
    private double speed = 4.0;

    private FreecamController() {}

    public static FreecamController get() {
        return INSTANCE;
    }

    public boolean isActive() {
        return active;
    }

    public void toggle(Minecraft client) {
        active = !active;
        if (active) {
            var camera = client.gameRenderer.getMainCamera();
            rigPos = camera.position();
            TrailersConfig.get().queueToast(String.format("Freecam dolly on (speed %.1f m/s, keypad +/- to adjust)", speed), false);
        } else {
            TrailersConfig.get().queueToast("Freecam off", false);
        }
    }

    public void tick(Minecraft client, float deltaSeconds) {
        if (!active || client.player == null) return;
        if (client.options.keyUp.isDown() || client.options.keyDown.isDown()) {
            boolean forward = client.options.keyUp.isDown();
            float yawRad = -client.player.getYRot() * ((float) Math.PI / 180F);
            Vec3 dir = forward ? new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad))
                    : new Vec3(Math.sin(yawRad), 0, -Math.cos(yawRad));
            rigPos = rigPos.add(dir.normalize().scale(speed * deltaSeconds));
        }
        if (client.options.keyJump.isDown()) {
            rigPos = rigPos.add(0, speed * deltaSeconds, 0);
        }
        if (client.options.keyShift.isDown()) {
            rigPos = rigPos.add(0, -speed * deltaSeconds, 0);
        }
    }

    public void adjustSpeed(double factor) {
        speed = Math.clamp(speed * factor, 0.25, 64.0);
    }

    public Vec3 position() {
        return rigPos;
    }

    public double speed() {
        return speed;
    }
}
