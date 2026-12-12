package com.trailersedition.vfx;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;

import java.util.random.RandomGenerator;

public final class WeatherFx {
    private static final WeatherFx INSTANCE = new WeatherFx();
    private static final RandomGenerator RANDOM = new java.util.Random();

    private WeatherFx() {}

    public static WeatherFx get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (!c.vfx.enabled || level == null || player == null) return;
        if (!level.isRaining() && !level.isThundering()) return;
        if (player.tickCount % 3 != 0) return;

        double strength = c.vfx.weatherSoften;
        if (strength <= 0) return;

        int mistCount = level.isThundering() ? 3 : 2;
        for (int i = 0; i < (int) Math.ceil(mistCount * strength); i++) {
            if (!ParticleBudget.get().trySpawn()) return;
            double x = player.getX() + (RANDOM.nextDouble() - 0.5) * 16;
            double z = player.getZ() + (RANDOM.nextDouble() - 0.5) * 16;
            double y = player.getY() + 0.4 + RANDOM.nextDouble() * 2;
            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0, 0.004, 0);
        }
    }
}
