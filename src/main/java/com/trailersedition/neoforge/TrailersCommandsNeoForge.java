package com.trailersedition.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import com.trailersedition.TrailersEdition;
import com.trailersedition.command.TrailerCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public final class TrailersCommandsNeoForge {
    private TrailersCommandsNeoForge() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(TrailerCommands.root(new TrailerCommands.SourceAdapter<>() {
            @Override
            public Minecraft client(CommandSourceStack source) {
                return Minecraft.getInstance();
            }

            @Override
            public void feedback(CommandSourceStack source, String message) {
                source.sendSuccess(() -> Component.literal(message), false);
            }
        }));
        TrailersEdition.LOGGER.debug("NeoForge client command tree registered");
    }
}

