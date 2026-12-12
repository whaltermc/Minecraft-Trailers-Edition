package com.trailersedition.render;

import com.trailersedition.TrailersEdition;
import com.trailersedition.config.TrailersConfig;
import com.trailersedition.util.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class PostEffectManager {
    private static final PostEffectManager INSTANCE = new PostEffectManager();

    private final List<String> applyMethods = List.of("setPostEffect", "loadEffect", "setEffect");
    private final List<String> clearMethods = List.of("clearEffect", "clearPostEffect", "shutdownEffect");

    private Method apply;
    private Method clear;
    private boolean methodsResolved;
    private boolean permanentlyDisabled;
    private String lastAppliedId;
    private String disabledPass;

    private final FrameClock frameClock = new FrameClock();

    private PostEffectManager() {}

    public static PostEffectManager get() {
        return INSTANCE;
    }

    public Identifier chainId() {
        TrailersConfig c = TrailersConfig.get();
        if (!c.shaders.enabled || permanentlyDisabled) return null;
        if (Compat.irisLikeActive()) {
            Compat.announceConflictOnce();
            return null;
        }
        String tier = c.shaders.tier().name().toLowerCase();
        if (disabledPass != null) {
            return Identifier.fromNamespaceAndPath(TrailersEdition.MOD_ID, tier + "_no_" + disabledPass);
        }
        String suffix = com.trailersedition.atmosphere.GradeController.get().chainSuffix();
        String name = tier + suffix;
        return Identifier.fromNamespaceAndPath(TrailersEdition.MOD_ID, name);
    }

    public void refreshFromConfig() {
        lastAppliedId = null;
    }

    public void clearEffect() {
        lastAppliedId = null;
        //? if <26.3 {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.gameRenderer == null) return;
        try {
            Method m = resolveClear(client.gameRenderer);
            if (m != null) m.invoke(client.gameRenderer);
        } catch (Throwable t) {
            TrailersEdition.LOGGER.debug("Could not clear post effect: {}", t.toString());
        }
        //? }
    }

    public void frame(Minecraft client) {
        frameClock.frame();
        //? if <26.3 {
        Identifier chain = chainId();
        if (chain == null) {
            if (lastAppliedId != null) {
                clearEffect();
            }
            return;
        }
        String id = chain.toString();
        if (id.equals(lastAppliedId)) return;

        if (client.gameRenderer == null || client.level == null) return;
        try {
            Method m = resolveApply(client.gameRenderer);
            if (m == null) {
                fail("post chain loader method not found", null);
                return;
            }
            m.invoke(client.gameRenderer, chain);
            lastAppliedId = id;
            TrailersEdition.LOGGER.info("Post chain applied: {}", id);
        } catch (Throwable t) {
            fail("post chain " + id + " failed", t);
        }
        //? }
    }

    public void disablePass(String pass) {
        disabledPass = pass;
        lastAppliedId = null;
    }

    private void fail(String what, Throwable t) {
        TrailersEdition.LOGGER.error("{}; disabling built-in post chain ({}{})",
                what, t == null ? "no cause" : t.toString(), " - vanilla rendering continues");
        permanentlyDisabled = true;
        lastAppliedId = null;
        TrailersConfig.get().queueToast("Built-in post effects unavailable; disabled for this session", true);
    }

    private Method resolveApply(Object gameRenderer) {
        if (methodsResolved) return apply;
        resolve(gameRenderer);
        return apply;
    }

    private Method resolveClear(Object gameRenderer) {
        if (methodsResolved) return clear;
        resolve(gameRenderer);
        return clear;
    }

    private void resolve(Object gameRenderer) {
        methodsResolved = true;
        apply = null;
        clear = null;
        for (Method m : gameRenderer.getClass().getDeclaredMethods()) {
            String name = m.getName();
            Class<?>[] params = m.getParameterTypes();
            if (apply == null && applyMethods.contains(name) && params.length == 1
                    && params[0].getSimpleName().equals("Identifier")) {
                m.setAccessible(true);
                apply = m;
            }
            if (clear == null && clearMethods.contains(name) && params.length == 0) {
                m.setAccessible(true);
                clear = m;
            }
        }
    }

    private int lowFpsTicks;

    public void tickAutoDrop(Minecraft client) {
        TrailersConfig c = TrailersConfig.get();
        if (!c.performance.autoTierDrop || permanentlyDisabled || chainId() == null) return;
        int fps = measuredFps();
        if (fps > 0 && fps < 25 && client.level != null) {
            lowFpsTicks++;
            if (lowFpsTicks > 100) {
                lowFpsTicks = 0;
                QualityTier current = c.shaders.tier();
                if (current.ordinal() > 0) {
                    QualityTier lowered = QualityTier.values()[current.ordinal() - 1];
                    c.shaders.tier = lowered.name();
                    c.save();
                    refreshFromConfig();
                    c.queueToast("Performance: quality tier lowered to " + lowered.label, false);
                }
            }
        } else {
            lowFpsTicks = 0;
        }
    }

    public int measuredFps() {
        return frameClock.fps();
    }

    public static final class FrameClock {
        private final List<Long> frames = new ArrayList<>();

        private void frame() {
            long now = System.nanoTime();
            frames.add(now);
            while (!frames.isEmpty() && now - frames.get(0) > 1_000_000_000L) {
                frames.remove(0);
            }
        }

        public int fps() {
            return frames.size();
        }
    }
}
