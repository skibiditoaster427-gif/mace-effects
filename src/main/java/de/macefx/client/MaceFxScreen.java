package de.macefx.client;

import de.macefx.Effect;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MaceFxScreen extends Screen {
    private final Config config;

    public MaceFxScreen(Config config) {
        super(Text.translatable("macefx.title"));
        this.config = config;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        int top = height / 2 - 88;

        for (Effect e : Effect.values()) {
            int i = e.ordinal();
            Text name = Text.translatable(e.translationKey());
            Text label = config.effect == i ? Text.literal("✔ ").append(name) : name;
            button(label, left + (i % 2) * 158, top + (i / 2) * 24, 150, () -> config.effect = i);
        }
        button(Text.translatable("macefx.intensity", config.intensity), left, top + 100, 308,
                () -> config.intensity = config.intensity % 3 + 1);
        button(toggle("macefx.sound", config.sound), left, top + 124, 150,
                () -> config.sound = !config.sound);
        button(toggle("macefx.smash_only", config.smashOnly), left + 158, top + 124, 150,
                () -> config.smashOnly = !config.smashOnly);

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
                .dimensions(width / 2 - 75, top + 156, 150, 20).build());
    }

    private Text toggle(String key, boolean on) {
        return Text.translatable(key, Text.translatable(on ? "options.on" : "options.off"));
    }

    private void button(Text label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> {
            action.run();
            config.save();
            config.send();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 108, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
