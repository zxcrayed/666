package com.chefsim.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.chefsim.net.ActionPacket;
import com.chefsim.net.Net;

public abstract class ChefScreen extends Screen {
    protected final int W, H;
    protected int x0, y0;
    private final String title;

    protected ChefScreen(String title, int w, int h) { super(Component.literal(title)); this.title = title; W = w; H = h; }

    @Override protected void init() { x0 = (width - W) / 2; y0 = (height - H) / 2; build(); }
    protected abstract void build();
    protected abstract void draw(GuiGraphics g, int mx, int my);
    protected void late(GuiGraphics g, int mx, int my) {}
    @Override public boolean isPauseScreen() { return false; }

    protected FancyButton btn(int x, int y, int w, int h, String t, Runnable r, int accent) {
        FancyButton b = new FancyButton(x, y, w, h, Component.literal(t), bt -> r.run());
        b.accent = accent;
        return addRenderableWidget(b);
    }

    protected void send(int action, int arg) { Net.CH.sendToServer(new ActionPacket(action, arg)); }

    protected void text(GuiGraphics g, String s, int x, int y, int col) { g.drawString(Ui.font(), s, x, y, col, false); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        Ui.window(g, x0, y0, W, H, title);
        g.drawString(Ui.font(), Ui.money(ClientStats.money), x0 + W - 12 - Ui.font().width(Ui.money(ClientStats.money)), y0 + 9, Ui.GREEN, true);
        draw(g, mx, my);
        super.render(g, mx, my, pt);
        late(g, mx, my);
    }
}
