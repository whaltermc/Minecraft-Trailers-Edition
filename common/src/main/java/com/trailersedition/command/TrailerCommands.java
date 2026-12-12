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

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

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

    public static <S> LiteralArgumentBuilder<S> root(SourceAdapter<S> adapter) {
        LiteralArgumentBuilder<S> root = LiteralArgumentBuilder.literal(ROOT);

        root.then(literal("path")
                .then(literal("add").executes(ctx -> {
                    adapter.client(ctx.getSource()).gameRenderer.getMainCamera();
                    CinematicCamera.get().getPathPlayer().addKeyframeFromCamera(adapter.client(ctx.getSource()));
                    adapter.feedback(ctx.getSource(), "Keyframe "
                            + CinematicCamera.get().getPathPlayer().path().size() + " added");
                    return 1;
                }))
                .then(literal("remove")
                        .then(arg("index", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int index = IntegerArgumentType.getInteger(ctx, "index") - 1;
                                    CinematicCamera.get().getPathPlayer().path().remove(index);
                                    adapter.feedback(ctx.getSource(), "Removed keyframe " + (index + 1));
                                    return 1;
                                })))
                .then(literal("clear").executes(ctx -> {
                    CinematicCamera.get().getPathPlayer().path().clear();
                    adapter.feedback(ctx.getSource(), "Cleared path");
                    return 1;
                }))
                .then(literal("play")
                        .executes(ctx -> play(adapter, ctx.getSource(), 1.0f, false))
                        .then(arg("speed", FloatArgumentType.floatArg(0.1f, 10f))
                                .executes(ctx -> play(adapter, ctx.getSource(),
                                        FloatArgumentType.getFloat(ctx, "speed"), false))
                                .then(literal("loop").executes(ctx -> play(adapter, ctx.getSource(),
                                        FloatArgumentType.getFloat(ctx, "speed"), true)))))
                .then(literal("stop").executes(ctx -> {
                    CinematicCamera.get().getPathPlayer().stop();
                    adapter.feedback(ctx.getSource(), "Stopped");
                    return 1;
                }))
                .then(literal("save")
                        .then(arg("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean ok = CinematicCamera.get().getPathPlayer().save(name);
                                    adapter.feedback(ctx.getSource(), ok ? "Saved path '" + name + "'" : "Save failed");
                                    return ok ? 1 : 0;
                                })))
                .then(literal("load")
                        .then(arg("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean ok = CinematicCamera.get().getPathPlayer().load(name);
                                    adapter.feedback(ctx.getSource(), ok ? "Loaded path '" + name + "'" : "No such path");
                                    return ok ? 1 : 0;
                                }))));

        root.then(literal("template")
                .then(arg("name", StringArgumentType.word()).suggests((ctx, builder) -> {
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

        root.then(literal("preset")
                .then(arg("name", StringArgumentType.word()).suggests((ctx, builder) -> {
                    PresetManager.available().forEach(builder::suggest);
                    return builder.buildFuture();
                }).executes(ctx -> {
                    String name = StringArgumentType.getString(ctx, "name");
                    boolean ok = PresetManager.apply(name);
                    if (ok) PostEffectManager.get().refreshFromConfig();
                    adapter.feedback(ctx.getSource(), ok ? "Preset '" + name + "' applied" : "No such preset");
                    return ok ? 1 : 0;
                })));

        root.then(literal("cinematic")
                .then(literal("on").executes(ctx -> setCinematic(adapter, ctx.getSource(), true)))
                .then(literal("off").executes(ctx -> setCinematic(adapter, ctx.getSource(), false))));

        root.then(literal("freecam")
                .executes(ctx -> {
                    FreecamController.get().toggle(adapter.client(ctx.getSource()));
                    return 1;
                })
                .then(literal("faster").executes(ctx -> {
                    FreecamController.get().adjustSpeed(1.5);
                    adapter.feedback(ctx.getSource(), "Freecam speed: "
                            + FreecamController.get().speed());
                    return 1;
                }))
                .then(literal("slower").executes(ctx -> {
                    FreecamController.get().adjustSpeed(1 / 1.5);
                    adapter.feedback(ctx.getSource(), "Freecam speed: "
                            + FreecamController.get().speed());
                    return 1;
                })));

        root.then(literal("shot").executes(ctx -> {
            boolean ok = com.trailersedition.util.ShotMetadata.capture(adapter.client(ctx.getSource()));
            adapter.feedback(ctx.getSource(), ok ? "Shot captured to screenshots/trailers_edition/" : "Capture failed");
            return ok ? 1 : 0;
        }));

        root.then(literal("reload").executes(ctx -> {
            TrailersConfig.load();
            PostEffectManager.get().refreshFromConfig();
            adapter.feedback(ctx.getSource(), "Config reloaded");
            return 1;
        }));

        root.then(literal("list").executes(ctx -> {
            CameraPathPlayer player = CinematicCamera.get().getPathPlayer();
            List<String> templates = List.copyOf(ShotTemplates.names().keySet());
            adapter.feedback(ctx.getSource(), "Keyframes: " + player.path().size()
                    + " | templates: " + String.join(", ", templates));
            return 1;
        }));

        return root;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int play(SourceAdapter adapter, Object source, float speed, boolean loop) {
        CinematicCamera.get().getPathPlayer().play(speed, loop);
        adapter.feedback(source, "Playing at " + speed + "x" + (loop ? " (loop)" : ""));
        return 1;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int setCinematic(SourceAdapter adapter, Object source, boolean on) {
        TrailersConfig.get().camera.enabled = on;
        adapter.feedback(source, "Cinematic mode " + (on ? "on" : "off"));
        return 1;
    }

    private static <S> LiteralArgumentBuilder<S> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    private static <S> RequiredArgumentBuilder<S, Integer> arg(String name, com.mojang.brigadier.arguments.IntegerArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    private static <S> RequiredArgumentBuilder<S, Float> arg(String name, com.mojang.brigadier.arguments.FloatArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    private static <S> RequiredArgumentBuilder<S, String> arg(String name, com.mojang.brigadier.arguments.StringArgumentType type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
