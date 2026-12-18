package com.chefsim.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.chefsim.Rules;

public final class Hud {
    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientStats.level <= 0 || mc.options.hideGui || mc.screen != null) return;
        int x = 6, y = 6, w = 128, h = 58;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xCC000000);
        g.fillGradient(x, y, x + w, y + h, 0xCC262B40, 0xCC171A28);
        g.fill(x, y, x + w, y + 1, Ui.GOLD);
        g.drawString(mc.font, Rules.STAGE[ClientStats.level - 1], x + 5, y + 5, Ui.GOLD, true);
        g.drawString(mc.font, Ui.money(ClientStats.money), x + 5, y + 16, Ui.GREEN, true);
        int L = ClientStats.level;
        if (L < Rules.MAX_LEVEL) {
            int prev = L == 1 ? 0 : Rules.XP_NEED[L - 2], need = Rules.XP_NEED[L - 1];
            Ui.bar(g, x + 5, y + 29, w - 10, 6, (ClientStats.xp - prev) / (double) (need - prev), Ui.BLUE);
        } else Ui.bar(g, x + 5, y + 29, w - 10, 6, 1, Ui.GOLD);
        Ui.bar(g, x + 5, y + 38, w - 10, 6, ClientStats.rep / 100.0, ClientStats.rep >= 60 ? Ui.GREEN : ClientStats.rep >= 30 ? Ui.GOLD : Ui.RED);
        g.drawString(mc.font, Ui.stars(ClientStats.stars) + "  декор " + ClientStats.decor, x + 5, y + 47, 0xFFFFD84D, false);
    }
    private Hud() {}
}
