package com.trailersedition.fabric;

import com.mojang.brigadier.CommandDispatcher;
import com.trailersedition.TrailersEdition;
import com.trailersedition.command.TrailerCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class TrailersCommandsFabric {
    private TrailersCommandsFabric() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(TrailerCommands.root(new TrailerCommands.SourceAdapter<>() {
            @Override
            public Minecraft client(FabricClientCommandSource source) {
                return Minecraft.getInstance();
            }

            @Override
            public void feedback(FabricClientCommandSource source, String message) {
                source.sendFeedback(Component.literal(message));
            }
        }));
        TrailersEdition.LOGGER.debug("Fabric client command tree registered");
    }
}
