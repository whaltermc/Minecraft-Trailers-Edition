package com.trailersedition.util;

import com.google.gson.JsonObject;
import com.trailersedition.TrailersEdition;
import com.trailersedition.camera.CinematicCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public final class ShotMetadata {
    private ShotMetadata() {}

    public static boolean capture(Minecraft client) {
        try {
            var camera = client.gameRenderer.getMainCamera();
            var pos = camera.getPosition();
            JsonObject root = new JsonObject();
            root.addProperty("capturedAt", Instant.now().toString());
            root.addProperty("x", pos.x);
            root.addProperty("y", pos.y);
            root.addProperty("z", pos.z);
            root.addProperty("yaw", camera.getYRot());
            root.addProperty("pitch", camera.getXRot());
            if (client.level != null) {
                root.addProperty("dayTime", client.level.getDayTime());
                root.addProperty("raining", client.level.isRaining());
                root.addProperty("thundering", client.level.isThundering());
                ResourceLocation biome = client.level.registryAccess()
                        .lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                        .getKey(client.level.getBiome(client.player != null
                                ? client.player.blockPosition() : BlockPos.containing(pos.x, pos.y, pos.z)).value());
                if (biome != null) root.addProperty("biome", biome.toString());
            }
            var pose = CinematicCamera.get().currentPose(client, 0.0f);
            if (pose != null) root.add("cinematicPose", pose.toJson());

            Path dir = Path.of("screenshots", TrailersEdition.MOD_ID);
            Files.createDirectories(dir);
            String stamp = Long.toString(System.currentTimeMillis());
            Files.writeString(dir.resolve("shot_" + stamp + ".json"), com.trailersedition.config.Toasts.gson().toJson(root));
            try {
                net.minecraft.client.Screenshot.grab(client.gameDirectory, client.getWindow(),
                        client.getMainRenderTarget(), component -> {});
            } catch (Throwable t) {
                TrailersEdition.LOGGER.warn("Screenshot capture unavailable: {}", t.toString());
            }
            return true;
        } catch (Throwable t) {
            TrailersEdition.LOGGER.error("Failed to capture shot metadata", t);
            return false;
        }
    }
}
