package com.trailersedition.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.trailersedition.TrailersEdition;
import com.trailersedition.camera.CameraPath;
import com.trailersedition.camera.CameraPathPlayer;
import com.trailersedition.camera.CinematicCamera;
import com.trailersedition.camera.FreecamController;
import com.trailersedition.camera.ShotTemplates;
import com.trailersedition.config.PresetManager;
import com.trailersedition.config.TrailersConfig;
import com.trailersedition.render.PostEffectManager;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class TrailerCommands {
    public static final String ROOT = "trailer";

    private TrailerCommands() {}

    public static void register() {
        TrailersEdition.LOGGER.debug("Trailer command tree available for loader dispatchers");
    }

    public interface SourceAdapter<S> {
        Minecraft client(S source);

        void feedback(S source, String message);
    }

    public static void attach(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(root(new SourceAdapter<>() {
            @Override
            public Minecraft client(CommandSourceStack source) {
                return Minecraft.getInstance();
            }

            @Override
            public void feedback(CommandSourceStack source, String message) {
                //? if >=26.1 {
                /*if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                    player.sendSystemMessage(Component.literal(message));
                }
                *///? } else {
                if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                    player.displayClientMessage(Component.literal(message), false);
                }
                //? }
            }
        }));
    }

    public static <S> LiteralArgumentBuilder<S> root(SourceAdapter<S> adapter) {
        LiteralArgumentBuilder<S> root = LiteralArgumentBuilder.literal(ROOT);

        root.then(TrailerCommands.<S>literal("path")
                .then(TrailerCommands.<S>literal("add").executes(ctx -> {
                    CinematicCamera.get().getPathPlayer().addKeyframeFromCamera(adapter.client(ctx.getSource()));
                    adapter.feedback(ctx.getSource(), "Keyframe "
                            + CinematicCamera.get().getPathPlayer().path().size() + " added");
                    return 1;
                }))
                .then(TrailerCommands.<S>literal("remove")
                        .then(TrailerCommands.<S>arg("index", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int index = IntegerArgumentType.getInteger(ctx, "index") - 1;
                                    CinematicCamera.get().getPathPlayer().path().remove(index);
                                    adapter.feedback(ctx.getSource(), "Removed keyframe " + (index + 1));
                                    return 1;
                                })))
                .then(TrailerCommands.<S>literal("clear").executes(ctx -> {
                    CinematicCamera.get().getPathPlayer().path().clear();
                    adapter.feedback(ctx.getSource(), "Cleared path");
                    return 1;
                }))
                .then(TrailerCommands.<S>literal("play")
                        .executes(ctx -> play(adapter, ctx.getSource(), 1.0f, false))
                        .then(TrailerCommands.<S>arg("speed", FloatArgumentType.floatArg(0.1f, 10f))
                                .executes(ctx -> play(adapter, ctx.getSource(),
                                        FloatArgumentType.getFloat(ctx, "speed"), false))
                                .then(TrailerCommands.<S>literal("loop").executes(ctx -> play(adapter, ctx.getSource(),
                                        FloatArgumentType.getFloat(ctx, "speed"), true)))))
                .then(TrailerCommands.<S>literal("stop").executes(ctx -> {
                    CinematicCamera.get().getPathPlayer().stop();
                    adapter.feedback(ctx.getSource(), "Stopped");
                    return 1;
                }))
                .then(TrailerCommands.<S>literal("save")
                        .then(TrailerCommands.<S>arg("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean ok = CinematicCamera.get().getPathPlayer().save(name);
                                    adapter.feedback(ctx.getSource(), ok ? "Saved path '" + name + "'" : "Save failed");
                                    return ok ? 1 : 0;
                                })))
                .then(TrailerCommands.<S>literal("load")
                        .then(TrailerCommands.<S>arg("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean ok = CinematicCamera.get().getPathPlayer().load(name);
                                    adapter.feedback(ctx.getSource(), ok ? "Loaded path '" + name + "'" : "No such path");
                                    return ok ? 1 : 0;
                                }))));

        root.then(TrailerCommands.<S>literal("template")
                .then(TrailerCommands.<S>arg("name", StringArgumentType.word()).suggests((ctx, builder) -> {
                    ShotTemplates.names().keySet().forEach(builder::suggest);
                    return builder.buildFuture();
                }).executes(ctx -> {
                    String name = StringArgumentType.getString(ctx, "name");
                    CameraPath path = ShotTemplates.build(name, adapter.client(ctx.getSource()));
                    if (path == null) {
                        adapter.feedback(ctx.getSource(), "Unknown template '" + name + "'");
                        return 0;
                    }
                    CinematicCamera.get().getPathPlayer().setPath(path);
                    CinematicCamera.get().getPathPlayer().play(1.0, false);
                    adapter.feedback(ctx.getSource(), "Template '" + name + "' playing");
                    return 1;
                })));

        root.then(TrailerCommands.<S>literal("preset")
                .then(TrailerCommands.<S>arg("name", StringArgumentType.word()).suggests((ctx, builder) -> {
                    PresetManager.available().forEach(builder::suggest);
                    return builder.buildFuture();
                }).executes(ctx -> {
                    String name = StringArgumentType.getString(ctx, "name");
                    boolean ok = PresetManager.apply(name);
                    if (ok) PostEffectManager.get().refreshFromConfig();
                    adapter.feedback(ctx.getSource(), ok ? "Preset '" + name + "' applied" : "No such preset");
                    return ok ? 1 : 0;
                })));

        root.then(TrailerCommands.<S>literal("cinematic")
                .then(TrailerCommands.<S>literal("on").executes(ctx -> setCinematic(adapter, ctx.getSource(), true)))
                .then(TrailerCommands.<S>literal("off").executes(ctx -> setCinematic(adapter, ctx.getSource(), false))));

        root.then(TrailerCommands.<S>literal("freecam")
                .executes(ctx -> {
                    FreecamController.get().toggle(adapter.client(ctx.getSource()));
                    return 1;
                })
                .then(TrailerCommands.<S>literal("faster").executes(ctx -> {
                    FreecamController.get().adjustSpeed(1.5);
                    adapter.feedback(ctx.getSource(), "Freecam speed: "
                            + FreecamController.get().speed());
                    return 1;
                }))
                .then(TrailerCommands.<S>literal("slower").executes(ctx -> {
                    FreecamController.get().adjustSpeed(1 / 1.5);
                    adapter.feedback(ctx.getSource(), "Freecam speed: "
                            + FreecamController.get().speed());
                    return 1;
                })));

        root.then(TrailerCommands.<S>literal("shot").executes(ctx -> {
            boolean ok = com.trailersedition.util.ShotMetadata.capture(adapter.client(ctx.getSource()));
            adapter.feedback(ctx.getSource(), ok ? "Shot captured to screenshots/trailers_edition/" : "Capture failed");
            return ok ? 1 : 0;
        }));

        root.then(TrailerCommands.<S>literal("reload").executes(ctx -> {
            TrailersConfig.load();
            PostEffectManager.get().refreshFromConfig();
            adapter.feedback(ctx.getSource(), "Config reloaded");
            return 1;
        }));

        root.then(TrailerCommands.<S>literal("list").executes(ctx -> {
            CameraPathPlayer player = CinematicCamera.get().getPathPlayer();
            List<String> templates = List.copyOf(ShotTemplates.names().keySet());
            adapter.feedback(ctx.getSource(), "Keyframes: " + player.path().size()
                    + " | templates: " + String.join(", ", templates));
            return 1;
        }));

        return root;
    }

    private static <S> int play(SourceAdapter<S> adapter, S source, float speed, boolean loop) {
        CinematicCamera.get().getPathPlayer().play(speed, loop);
        adapter.feedback(source, "Playing at " + speed + "x" + (loop ? " (loop)" : ""));
        return 1;
    }

    private static <S> int setCinematic(SourceAdapter<S> adapter, S source, boolean on) {
        TrailersConfig.get().camera.enabled = on;
        adapter.feedback(source, "Cinematic mode " + (on ? "on" : "off"));
        return 1;
    }

    private static <S> LiteralArgumentBuilder<S> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    private static <S> RequiredArgumentBuilder<S, Integer> arg(String name, IntegerArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    private static <S> RequiredArgumentBuilder<S, Float> arg(String name, FloatArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    private static <S> RequiredArgumentBuilder<S, String> arg(String name, StringArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
