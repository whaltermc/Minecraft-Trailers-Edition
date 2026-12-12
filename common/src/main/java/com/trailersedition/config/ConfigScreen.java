package com.trailersedition.config;

import com.trailersedition.TrailersEdition;
import com.trailersedition.render.QualityTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ConfigScreen extends Screen {
    private static final int SECTION_WIDTH = 240;
    private final Screen parent;
    private int left;
    private int top;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("gui.trailers_edition.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TrailersConfig c = TrailersConfig.get();
        int columns = 2;
        int spacing = 8;
        left = (this.width - (columns * SECTION_WIDTH + spacing)) / 2;
        top = Math.max(30, this.height / 2 - 105);

        int col = 0;
        int y = top;

        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.camera"), left, y - 14));
        addRenderableWidget(toggle(left, y, "gui.trailers_edition.camera.cinematic", c.camera.enabled,
                v -> c.camera.enabled = v));
        y += 22;
        addRenderableWidget(slider(left, y, "gui.trailers_edition.camera.fov", c.camera.fovMultiplier, 0.5, 2.0,
                v -> c.camera.fovMultiplier = v));
        y += 22;
        addRenderableWidget(slider(left, y, "gui.trailers_edition.camera.damping", c.camera.damping, 0.0, 0.95,
                v -> c.camera.damping = v));
        y += 22;
        addRenderableWidget(slider(left, y, "gui.trailers_edition.camera.letterbox", c.camera.letterboxAspect, 1.78, 2.76,
                v -> c.camera.letterboxAspect = v));
        y += 22;
        addRenderableWidget(slider(left, y, "gui.trailers_edition.camera.shake", c.camera.handheldShake, 0.0, 1.0,
                v -> c.camera.handheldShake = v));
        y += 30;

        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.shaders"), left, y - 14));
        addRenderableWidget(Button.builder(toggleLabel("gui.trailers_edition.shaders.enabled", c.shaders.enabled),
                        b -> {
                            c.shaders.enabled = !c.shaders.enabled;
                            b.setMessage(toggleLabel("gui.trailers_edition.shaders.enabled", c.shaders.enabled));
                        })
                .bounds(left, y, SECTION_WIDTH - 110, 20).build());
        addRenderableWidget(Button.builder(
                        Component.literal("Tier: " + c.shaders.tier()),
                        b -> {
                            QualityTier next = QualityTier.values()[(c.shaders.tier().ordinal() + 1) % QualityTier.values().length];
                            c.shaders.tier = next.name();
                            b.setMessage(Component.literal("Tier: " + next));
                        })
                .bounds(left + SECTION_WIDTH - 106, y, 106, 20).build());
        y += 24;

        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.animation"), left, y - 14));
        addRenderableWidget(slider(left, y, "gui.trailers_edition.animation.hand_sway", c.animation.handSway, 0.0, 1.0,
                v -> c.animation.handSway = v));
        y += 22;
        addRenderableWidget(slider(left, y, "gui.trailers_edition.animation.body_lean", c.animation.bodyLean, 0.0, 1.0,
                v -> c.animation.bodyLean = v));
        y += 30;

        int colX = left + SECTION_WIDTH + spacing;
        y = top;
        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.vfx"), colX, y - 14));
        addRenderableWidget(toggle(colX, y, "gui.trailers_edition.vfx.enabled", c.vfx.enabled, v -> c.vfx.enabled = v));
        y += 22;
        addRenderableWidget(slider(colX, y, "gui.trailers_edition.vfx.budget", c.vfx.particleBudget / 1000.0, 0.0, 1.5,
                v -> c.vfx.particleBudget = (int) (v * 1000)));
        y += 22;
        addRenderableWidget(slider(colX, y, "gui.trailers_edition.vfx.dust", c.vfx.dustMotes, 0.0, 1.0,
                v -> c.vfx.dustMotes = v));
        y += 30;

        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.atmosphere"), colX, y - 14));
        addRenderableWidget(toggle(colX, y, "gui.trailers_edition.atmosphere.enabled", c.atmosphere.enabled,
                v -> c.atmosphere.enabled = v));
        y += 22;
        addRenderableWidget(slider(colX, y, "gui.trailers_edition.atmosphere.fog", c.atmosphere.fogStrength, 0.0, 1.0,
                v -> c.atmosphere.fogStrength = v));
        y += 22;
        addRenderableWidget(slider(colX, y, "gui.trailers_edition.atmosphere.sun_glow", c.atmosphere.sunGlow, 0.0, 1.0,
                v -> c.atmosphere.sunGlow = v));
        y += 30;

        addRenderableWidget(new Title(Component.translatable("gui.trailers_edition.section.presets"), colX, y - 14));
        addRenderableWidget(Button.builder(
                        Component.literal("Preset: " + c.activePreset),
                        b -> {
                            java.util.List<String> all = PresetManager.available();
                            int i = Math.max(0, all.indexOf(c.activePreset));
                            String next = all.get((i + 1) % all.size());
                            PresetManager.apply(next);
                            b.setMessage(Component.literal("Preset: " + next));
                        })
                .bounds(colX, y, SECTION_WIDTH, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, this.height - 32, 200, 20).build());
    }

    @Override
    public void onClose() {
        TrailersConfig.get().save();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
    }

    private Button toggle(int x, int y, String key, boolean value, java.util.function.Consumer<Boolean> setter) {
        return Button.builder(toggleLabel(key, value), b -> {
            setter.accept(!value);
            b.setMessage(toggleLabel(key, !value));
        }).bounds(x, y, SECTION_WIDTH, 20).build();
    }

    private static Component toggleLabel(String key, boolean value) {
        return Component.translatable(key).append(": ")
                .append(value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private AbstractSliderButton slider(int x, int y, String key, double value, double min, double max,
                                        java.util.function.DoubleConsumer setter) {
        return new AbstractSliderButton(x, y, SECTION_WIDTH, 20, Component.empty(), (value - min) / (max - min)) {
            @Override
            protected void updateMessage() {
                setMessage(Component.translatable(key).append(": ")
                        .append(String.format("%.2f", min + value * (max - min))));
            }

            @Override
            protected void applyValue() {
                setter.accept(min + value * (max - min));
            }
        };
    }

    private static final class Title extends AbstractWidget {
        private Title(Component message, int x, int y) {
            super(x, y, SECTION_WIDTH, 12, message);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, getMessage(), getX(), getY(), 0xFFD080);
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {}

        @Override
        protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {}

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return false;
        }
    }
}
