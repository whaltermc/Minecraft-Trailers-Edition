package com.trailersedition.animation;

import com.trailersedition.camera.CinematicCamera;
import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

import java.util.Random;

public final class EmoteDirector {
    private static final EmoteDirector INSTANCE = new EmoteDirector();

    private final Random random = new Random();
    private int cooldown = 100;
    private int lookTicks;
    private int crouchTicks;
    private float lookYaw;
    private float lookPitch;

    private EmoteDirector() {}

    public static EmoteDirector get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        if (!c.animation.emotes || client.player == null || client.level == null) return;
        boolean performing = c.camera.enabled || CinematicCamera.get().getPathPlayer().isPlaying();
        if (!performing) {
            if (crouchTicks > 0) {
                crouchTicks = 0;
                client.player.setShiftKeyDown(false);
            }
            lookTicks = 0;
            cooldown = 60;
            return;
        }

        if (crouchTicks > 0) {
            if (--crouchTicks == 0) {
                client.player.setShiftKeyDown(false);
            }
            return;
        }

        if (lookTicks > 0) {
            client.player.setYRot(client.player.getYRot() + (lookYaw - client.player.getYRot()) * 0.2f);
            client.player.setXRot(client.player.getXRot() + (lookPitch - client.player.getXRot()) * 0.2f);
            if (--lookTicks == 0) {
                cooldown = 80 + random.nextInt(140);
            }
            return;
        }

        if (--cooldown > 0) return;

        int beat = random.nextInt(3);
        switch (beat) {
            case 0 -> swing(client);
            case 1 -> startLook(client);
            default -> {
                client.player.setShiftKeyDown(true);
                crouchTicks = 14 + random.nextInt(10);
            }
        }
        if (beat == 0) {
            cooldown = 80 + random.nextInt(140);
        }
    }

    private void swing(Minecraft client) {
        //? if >=26.3 {
        /*client.player.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        *///? } else {
        client.player.swing(InteractionHand.MAIN_HAND);
        //? }
    }

    private void startLook(Minecraft client) {
        Entity target = null;
        double best = 12.0 * 12.0;
        for (Entity e : client.level.entitiesForRendering()) {
            if (e == client.player) continue;
            double d = e.distanceToSqr(client.player);
            if (d < best) {
                best = d;
                target = e;
            }
        }
        double dx;
        double dy;
        double dz;
        if (target != null) {
            dx = target.getX() - client.player.getX();
            dy = target.getEyeY() - client.player.getEyeY();
            dz = target.getZ() - client.player.getZ();
        } else {
            float yaw = client.player.getYRot() + (random.nextFloat() - 0.5f) * 140.0f;
            double dist = 8.0 + random.nextInt(8);
            dx = -Math.sin(Math.toRadians(yaw)) * dist;
            dz = Math.cos(Math.toRadians(yaw)) * dist;
            dy = (random.nextFloat() - 0.35f) * 6.0;
        }
        double horiz = Math.sqrt(dx * dx + dz * dz);
        lookYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        lookPitch = (float) Math.toDegrees(Math.atan2(-dy, horiz));
        lookTicks = 20 + random.nextInt(30);
        if (target != null) {
            cooldown = 0;
        }
    }
}
