package com.trailersedition.fabric;

import com.trailersedition.TrailersEdition;
import com.trailersedition.input.Keybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class TrailersEditionFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TrailersEdition.init();
        TrailersEdition.registerCommands();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                TrailersCommandsFabric.register(dispatcher));

        registerKeybinds();

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.isWindowActive() && client.screen == null) {
                Keybinds.pollKeybinds(client);
            }
            TrailersEdition.onClientTick(client);
            TrailersEdition.onFrame(client, 0.0f);
        });
    }

    private static void registerKeybinds() {
        //? if >=26.1 {
        java.util.function.Consumer<KeyMapping> registrar = mapping ->
                net.fabricmc.fabric.api.client.keybinding.v1.KeyMappingHelper.registerKeyMapping(mapping);
        //? } else {
        java.util.function.Consumer<KeyMapping> registrar = mapping ->
                net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(mapping);
        //? }
        Keybinds.registerFabric(registrar);
    }
}
