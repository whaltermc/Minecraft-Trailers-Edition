package com.trailersedition.neoforge;

import com.trailersedition.TrailersEdition;
import com.trailersedition.input.Keybinds;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = TrailersEdition.MOD_ID, dist = Dist.CLIENT)
public final class TrailersEditionNeoForge {
    public TrailersEditionNeoForge(ModContainer container) {
        TrailersEdition.init();
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        Keybinds.registerNeoForge(event);
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterClientCommandsEvent event) {
        TrailersEdition.registerCommands();
        com.trailersedition.command.TrailerCommands.attach(event.getDispatcher());
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.isWindowActive()) {
            Keybinds.pollKeybinds(client);
        }
        TrailersEdition.onClientTick(client);
    }

    @SubscribeEvent
    static void onRenderFrame(RenderFrameEvent.Pre event) {
        TrailersEdition.onFrame(Minecraft.getInstance(), (float) event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }
}
