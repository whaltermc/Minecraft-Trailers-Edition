package com.trailersedition.vfx;

import com.trailersedition.config.TrailersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.lighting.LevelLightEngine;

import java.util.random.RandomGenerator;

public final class AmbientParticles {
    private static final AmbientParticles INSTANCE = new AmbientParticles();
    private static final RandomGenerator RANDOM = new java.util.Random();
    private static final double CULL_SQ = 48 * 48;

    private AmbientParticles() {}

    public static AmbientParticles get() {
        return INSTANCE;
    }

    public void tick(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        ParticleBudget.get().updateBudget(c.vfx.particleBudget);
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (!c.vfx.enabled || player == null || level == null) return;

        BlockPos pos = player.blockPosition();

        if (player.tickCount % 4 != 0) return;

        if (c.vfx.dustMotes > 0 && level.canSeeSkyFromBelowWater(pos) && isBright(level, pos)) {
            spawnAround(client, player, (int) Math.ceil(2 * c.vfx.dustMotes), ParticleTypes.END_ROD, 0.008, 6.0, 2.0);
        }

        long dayTime = level.getDayTime() % 24000L;
        boolean night = dayTime > 13000 && dayTime < 23000;
        if (night && c.vfx.fireflies > 0 && level.canSeeSkyFromBelowWater(pos)) {
            spawnAround(client, player, (int) Math.ceil(2 * c.vfx.fireflies), ParticleTypes.FIREFLY, 0.006, 10.0, 1.2);
        }

        if (isCave(level, pos) && c.vfx.dustMotes > 0) {
            spawnAround(client, player, (int) Math.ceil(1 * c.vfx.dustMotes), ParticleTypes.ASH, 0.01, 8.0, 2.5);
        }

        if (c.vfx.glowBoost > 0 && nearLava(level, pos)) {
            spawnAround(client, player, (int) Math.ceil(2 * c.vfx.glowBoost), ParticleTypes.SMALL_FLAME, 0.02, 4.0, 1.5);
        }
    }

    private void spawnAround(Minecraft client, LocalPlayer player, int count,
                             net.minecraft.core.particles.SimpleParticleType type,
                             double chance, double radius, double speed) {
        ClientLevel level = client.level;
        if (level == null) return;
        for (int i = 0; i < count; i++) {
            if (RANDOM.nextDouble() > chance * 8) continue;
            if (!ParticleBudget.get().trySpawn()) return;
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            double dist = 1.5 + RANDOM.nextDouble() * radius;
            double x = player.getX() + Math.cos(angle) * dist;
            double z = player.getZ() + Math.sin(angle) * dist;
            double y = player.getY() + (RANDOM.nextDouble() - 0.3) * speed;
            level.addParticle(type, x, y, z,
                    (RANDOM.nextDouble() - 0.5) * 0.01,
                    (RANDOM.nextDouble() - 0.2) * 0.012,
                    (RANDOM.nextDouble() - 0.5) * 0.01);
        }
    }

    private static boolean isBright(ClientLevel level, BlockPos pos) {
        try {
            LevelLightEngine light = level.getLightEngine();
            return light.getLayerListener(net.minecraft.world.level.LightLayer.SKY).getLightValue(pos) >= 14;
        } catch (Throwable t) {
            return level.getMaxLocalRawBrightness(pos) >= 14;
        }
    }

    private static boolean isCave(ClientLevel level, BlockPos pos) {
        return !level.canSeeSkyFromBelowWater(pos) && level.getMaxLocalRawBrightness(pos) < 4;
    }

    private static boolean nearLava(ClientLevel level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) {
            if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA)) return true;
        }
        return false;
    }
}
