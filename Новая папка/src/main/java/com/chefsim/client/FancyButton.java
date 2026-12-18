package com.chefsim.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class FancyButton extends Button {
    public int accent = Ui.GOLD;
    public FancyButton(int x, int y, int w, int h, Component msg, OnPress press) {
        super(x, y, w, h, msg, press, DEFAULT_NARRATION);
    }
    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        int c = !active ? 0xFF22252F : isHoveredOrFocused() ? 0xFF4A5478 : 0xFF353C58;
        g.fill(getX(), getY(), getX() + width, getY() + height, 0xFF0B0D14);
        g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, c);
        if (active) g.fill(getX() + 1, getY() + height - 3, getX() + width - 1, getY() + height - 1, accent);
        g.drawCenteredString(Ui.font(), getMessage(), getX() + width / 2, getY() + (height - 8) / 2 - 1,
                active ? 0xFFFFFFFF : 0xFF6C7186);
    }
}
