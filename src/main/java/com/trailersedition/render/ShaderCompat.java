package com.trailersedition.render;

import com.trailersedition.util.Compat;

public final class ShaderCompat {
    private ShaderCompat() {}

    public static boolean builtInChainAvailable() {
        return !Compat.irisLikeActive() && PostEffectManager.get().chainId() != null;
    }

    public static String activeChain() {
        var id = PostEffectManager.get().chainId();
        return id == null ? null : id.toString();
    }
}
