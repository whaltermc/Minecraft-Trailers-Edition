package com.trailersedition.vfx;

public final class ParticleBudget {
    private static final ParticleBudget INSTANCE = new ParticleBudget();

    private int spawnedThisTick;
    private int maxPerTick = 120;

    private ParticleBudget() {}

    public static ParticleBudget get() {
        return INSTANCE;
    }

    public void tick() {
        spawnedThisTick = 0;
    }

    public void updateBudget(int configuredBudget) {
        this.maxPerTick = Math.max(0, configuredBudget / 4);
    }

    public boolean trySpawn() {
        if (spawnedThisTick >= maxPerTick) return false;
        spawnedThisTick++;
        return true;
    }

    public int usedThisTick() {
        return spawnedThisTick;
    }
}
