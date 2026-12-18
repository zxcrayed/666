package com.chefsim.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import com.chefsim.Content;
import com.chefsim.CustomerType;
import com.chefsim.Dish;
import com.chefsim.Rules;
import com.chefsim.net.ActionPacket;

public class RegisterScreen extends ChefScreen {
    private int tab = 0;
    private FancyButton upgrade;

    public RegisterScreen() { super("Касса — управление заведением", 380, 250); }

    @Override protected void build() {
        btn(x0 + 10, y0 + 30, 80, 16, "Обзор", () -> tab = 0, Ui.GOLD);
        btn(x0 + 94, y0 + 30, 80, 16, "Клиенты", () -> tab = 1, Ui.BLUE);
        upgrade = btn(x0 + 10, y0 + H - 28, 250, 20, "", () -> send(ActionPacket.UPGRADE, 0), Ui.GREEN);
        btn(x0 + W - 100, y0 + H - 28, 90, 20, "Закрыть", this::onClose, Ui.RED);
    }

    private String err() { return Rules.upgradeError(ClientStats.level, ClientStats.xp, ClientStats.money, ClientStats.decor, ClientStats.rep); }

    @Override protected void draw(GuiGraphics g, int mx, int my) {
        int L = ClientStats.level;
        String e = err();
        upgrade.active = e == null;
        upgrade.setMessage(net.minecraft.network.chat.Component.literal(L >= Rules.MAX_LEVEL ? "Максимальный уровень!"
                : "Улучшить до «" + Rules.STAGE[L] + "» — " + Ui.money(Rules.UP_COST[L - 1])));
        if (tab == 0) overview(g, L, e); else clients(g);
    }

    private void overview(GuiGraphics g, int L, String err) {
        int x = x0 + 10, y = y0 + 52;
        Ui.card(g, x, y, 170, 150);
        text(g, Rules.STAGE[L - 1], x + 8, y + 7, Ui.GOLD);
        text(g, "Уровень " + L + " / " + Rules.MAX_LEVEL, x + 8, y + 19, Ui.DIM);
        // опыт
        if (L < Rules.MAX_LEVEL) {
            int prev = L == 1 ? 0 : Rules.XP_NEED[L - 2], need = Rules.XP_NEED[L - 1];
            text(g, "Опыт: " + ClientStats.xp + " / " + need, x + 8, y + 34, Ui.TXT);
            Ui.bar(g, x + 8, y + 45, 154, 8, (ClientStats.xp - prev) / (double) (need - prev), Ui.BLUE);
        } else text(g, "Опыт: " + ClientStats.xp, x + 8, y + 34, Ui.TXT);
        text(g, "Репутация: " + ClientStats.rep + " / 100", x + 8, y + 60, Ui.TXT);
        Ui.bar(g, x + 8, y + 71, 154, 8, ClientStats.rep / 100.0, ClientStats.rep >= 60 ? Ui.GREEN : ClientStats.rep >= 30 ? Ui.GOLD : Ui.RED);
        text(g, "Звёзды Мишлен: " + Ui.stars(ClientStats.stars), x + 8, y + 88, 0xFFFFD84D);
        text(g, "Декор: " + ClientStats.decor, x + 8, y + 102, Ui.TXT);
        text(g, "Обслужено: " + ClientStats.served, x + 8, y + 116, Ui.TXT);
        if (ClientStats.buzz > 0) text(g, "Блогер: поток x2 ещё " + ClientStats.buzz + "с", x + 8, y + 132, 0xFFE070FF);

        // меню
        int mxp = x0 + 190, my = y0 + 52;
        Ui.card(g, mxp, my, 180, 150);
        text(g, "Меню", mxp + 8, my + 5, Ui.GOLD);
        Dish[] ds = Dish.values();
        int shown = 0;
        for (int i = 0; i < ds.length; i++) {
            int col = shown / 8, row = shown % 8;
            // два столбца иконок с ценой
            int ix = mxp + 8 + col * 88, iy = my + 18 + row * 16;
            boolean open = ds[i].tier <= L;
            ItemStack st = new ItemStack(Content.DISHES.get(ds[i]).get());
            if (open) { g.renderItem(st, ix, iy - 2); text(g, "$" + ds[i].price, ix + 20, iy + 2, Ui.GREEN); }
            else { text(g, "ур." + ds[i].tier, ix + 20, iy + 2, Ui.DIM); }
            if (++shown >= 16) break;
        }
        // требования
        text(g, err == null ? "Всё готово к улучшению!" : "Улучшение: " + err, x0 + 10, y0 + H - 42, err == null ? Ui.GREEN : Ui.DIM);
        // подсказка по меню
        text(g, "Новые блюда открываются с уровнем", mxp + 8, my + 138 - 10, Ui.DIM);
    }

    private void clients(GuiGraphics g) {
        int y = y0 + 54;
        for (CustomerType t : CustomerType.values()) {
            Ui.card(g, x0 + 10, y, W - 20, 25);
            boolean open = ClientStats.level >= t.minLevel;
            int col = open ? 0xFF000000 | colorOf(t) : Ui.DIM;
            text(g, t.title, x0 + 18, y + 4, col);
            text(g, open ? "x" + t.mult + " к цене • " + t.patienceSec + "с терпения • +" + t.xp + " опыта"
                         : "Откроется на уровне " + t.minLevel, x0 + 80, y + 4, open ? Ui.TXT : Ui.DIM);
            text(g, t.desc, x0 + 18, y + 14, Ui.DIM);
            y += 28;
        }
    }

    private static int colorOf(CustomerType t) {
        Integer c = t.color.getColor();
        return c == null ? 0xFFFFFF : c;
    }
}
