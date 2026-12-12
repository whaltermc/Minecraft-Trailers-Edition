package com.trailersedition.util;

import com.trailersedition.TrailersEdition;
import com.trailersedition.config.TrailersConfig;

public final class Compat {
    private static boolean scanned;
    private static boolean irisLike;
    private static boolean sodiumLike;
    private static boolean announced;

    private static final String[] IRIS_CLASSES = {
            "net.irisshaders.iris.Iris",
            "net.coderbot.iris.Iris"
    };
    private static final String[] SODIUM_CLASSES = {
            "net.coderbot.mods.sodium.SodiumClientMod",
            "me.jellysquid.mods.sodium.client.SodiumClientMod",
            "org.embeddedt.embeddium.impl.Embeddium"
    };

    private Compat() {}

    public static void scan() {
        if (scanned) return;
        scanned = true;
        irisLike = anyClassPresent(IRIS_CLASSES);
        sodiumLike = anyClassPresent(SODIUM_CLASSES);
        if (irisLike || sodiumLike) {
            TrailersEdition.LOGGER.info("Detected shader/optimation mod (iris-like: {}, sodium-like: {}); "
                    + "built-in post chain will be disabled if a shader pack is active", irisLike, sodiumLike);
        }
    }

    public static boolean irisLikeActive() {
        return irisLike;
    }

    public static boolean sodiumLikePresent() {
        return sodiumLike;
    }

    public static void announceConflictOnce() {
        if (announced || !(irisLike || sodiumLike)) return;
        announced = true;
        TrailersConfig.get().queueToast(
                "Shader mod detected; built-in post chain disabled to avoid conflicts", false);
    }

    private static boolean anyClassPresent(String[] names) {
        for (String name : names) {
            try {
                Class.forName(name, false, Compat.class.getClassLoader());
                return true;
            } catch (ClassNotFoundException | LinkageError ignored) {
            }
        }
        return false;
    }
}
