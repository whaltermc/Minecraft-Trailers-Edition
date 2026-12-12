package com.trailersedition.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.trailersedition.TrailersEdition;
import com.trailersedition.render.QualityTier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Toasts {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Toasts() {}

    public static void info(Minecraft client, String message) {
        show(client, Component.literal(TrailersEdition.MOD_NAME).withStyle(ChatFormatting.GOLD),
                Component.literal(message));
    }

    public static void warn(Minecraft client, String message) {
        show(client, Component.literal(TrailersEdition.MOD_NAME).withStyle(ChatFormatting.RED),
                Component.literal(message));
    }

    private static void show(Minecraft client, Component title, Component message) {
        try {
            //? if >=26.2 {
            /*client.gui.toastManager().addToast(new net.minecraft.client.gui.components.toasts.SystemToast(
                    net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    title, message));
            *///? } else {
            client.getToastManager().addToast(new net.minecraft.client.gui.components.toasts.SystemToast(
                    net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    title, message));
            //? }
        } catch (Throwable t) {
            if (client.player != null) {
                //? if >=26.1 {
                /*client.player.sendOverlayMessage(title.copy().append(": ").append(message));
                *///? } else {
                client.player.displayClientMessage(title.copy().append(": ").append(message), true);
                //? }
            }
        }
    }

    public static Path configDir() {
        return Path.of("config", TrailersEdition.MOD_ID);
    }

    public static Gson gson() {
        return GSON;
    }
}
