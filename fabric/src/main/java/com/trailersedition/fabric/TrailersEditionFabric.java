package com.trailersedition.fabric;

import com.trailersedition.TrailersEdition;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

@Environment(EnvType.CLIENT)
public final class TrailersEditionFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TrailersEdition.init();
        TrailersEdition.registerCommands();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                TrailersCommandsFabric.register(dispatcher));
        ClientTickEvents.END_CLIENT_TICK.register(TrailersEdition::onClientTick);
        WorldRenderEvents.START.register(ctx -> {
            net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
            TrailersEdition.onFrame(client, ctx.tickCounter().getGameTimeDeltaPartialTick(false));
        });
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.WORLD_UNLOAD.register((screen, newScreen) -> {
            if (newScreen == null) TrailersEdition.onWorldUnload();
        });
    }
}
