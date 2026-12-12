package com.trailersedition.animation;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ImpactEffects {
    private static final ImpactEffects INSTANCE = new ImpactEffects();

    private double shakeAmplitude;
    private double lastFallDistance;
    private double lastHealth;
    private boolean initialized;

    private ImpactEffects() {}

    public static ImpactEffects get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        LocalPlayer player = client.player;
        if (player == null) {
            initialized = false;
            shakeAmplitude = 0;
            return;
        }
        if (!initialized) {
            lastFallDistance = player.fallDistance;
            lastHealth = player.getHealth();
            initialized = true;
        }

        double intensity = c.animation.impactShake;
        if (player.onGround() && lastFallDistance > 1.5 && intensity > 0) {
            shakeAmplitude = Math.min(1.0, lastFallDistance / 12.0) * intensity;
            spawnImpactParticles(client, player, Math.min(1.0, lastFallDistance / 12.0) * c.vfx.impactParticles);
        }
        lastFallDistance = player.fallDistance;

        if (lastHealth - player.getHealth() > 0.5 && intensity > 0) {
            shakeAmplitude = Math.max(shakeAmplitude, 0.6 * intensity);
        }
        lastHealth = player.getHealth();

        shakeAmplitude *= 0.82;
        if (shakeAmplitude < 0.01) shakeAmplitude = 0;
    }

    private void spawnImpactParticles(Minecraft client, LocalPlayer player, double amount) {
        if (amount <= 0.01 || client.level == null) return;
        int count = (int) Math.ceil(amount * 14);
        Vec3 pos = player.position();
        for (int i = 0; i < count; i++) {
            if (!com.trailersedition.vfx.ParticleBudget.get().trySpawn()) return;
            double angle = client.level.getRandom().nextDouble() * Math.PI * 2;
            double dist = 0.3 + client.level.getRandom().nextDouble() * 0.7;
            client.level.addParticle(ParticleTypes.CLOUD,
                    pos.x + Math.cos(angle) * dist,
                    pos.y + 0.1,
                    pos.z + Math.sin(angle) * dist,
                    Math.cos(angle) * 0.05, 0.02, Math.sin(angle) * 0.05);
        }
    }

    public double yawShake() {
        return shakeAmplitude * Mth.sin(shakeAmplitude * 40.0f) * 1.4;
    }

    public double pitchShake() {
        return shakeAmplitude * Mth.cos(shakeAmplitude * 34.0f) * 1.1;
    }

    public boolean active() {
        return shakeAmplitude > 0.01;
    }
}
