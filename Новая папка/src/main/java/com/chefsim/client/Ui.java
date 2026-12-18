package com.chefsim.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class Ui {
    public static final int BG = 0xF0141620, CARD = 0xFF222636, EDGE = 0xFF3B4259;
    public static final int GOLD = 0xFFF2B93B, GREEN = 0xFF4CD27A, RED = 0xFFE5534B, TXT = 0xFFE8EAF2, DIM = 0xFF8A90A6, BLUE = 0xFF4DA3FF;

    public static Font font() { return Minecraft.getInstance().font; }

    public static void window(GuiGraphics g, int x, int y, int w, int h, String title) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xAA000000);
        g.fill(x, y, x + w, y + h, BG);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + 24, 0xFF2D3350, 0xFF1A1D2D);
        g.fill(x, y, x + w, y + 1, GOLD);
        g.fill(x, y + 24, x + w, y + 25, EDGE);
        g.fill(x, y, x + 1, y + h, EDGE);
        g.fill(x + w - 1, y, x + w, y + h, EDGE);
        g.fill(x, y + h - 1, x + w, y + h, EDGE);
        g.drawString(font(), title, x + 10, y + 9, GOLD, true);
    }

    public static void card(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, EDGE);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF272C40, 0xFF1D2132);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, double f, int col) {
        f = Math.max(0, Math.min(1, f));
        g.fill(x, y, x + w, y + h, 0xFF0B0D14);
        int fw = (int) ((w - 2) * f);
        if (fw > 0) {
            g.fill(x + 1, y + 1, x + 1 + fw, y + h - 1, col);
            g.fillGradient(x + 1, y + 1, x + 1 + fw, y + 1 + (h - 2) / 2, 0x66FFFFFF, 0x00FFFFFF);
        }
    }

    public static String money(long m) { return "$" + String.format("%,d", m).replace('\u00a0', ' '); }
    public static String stars(int n) { return "★".repeat(n) + "☆".repeat(Math.max(0, 3 - n)); }
    private Ui() {}
}
