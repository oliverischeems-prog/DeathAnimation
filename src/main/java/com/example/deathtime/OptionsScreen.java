package com.example.deathtime;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class OptionsScreen extends Screen {
    public OptionsScreen() { super(Component.literal("Death Timer")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 20;
        addRenderableWidget(new AbstractSliderButton(x, y, 200, 20, label(), (DeathTimer.ticks - 10) / 190.0) {
            @Override protected void updateMessage() { setMessage(label()); }
            @Override protected void applyValue() { DeathTimer.ticks = 10 + (int) Math.round(value * 190); }
        });
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x, y + 26, 200, 20).build());
    }

    private static Component label() {
        return Component.literal(String.format("Death animation: %.1f s", DeathTimer.ticks / 20f));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFFFF);
    }

    @Override
    public void removed() { DeathTimer.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
