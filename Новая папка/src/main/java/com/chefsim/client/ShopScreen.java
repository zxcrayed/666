package com.chefsim.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.chefsim.Rules;
import com.chefsim.Shop;
import com.chefsim.net.ActionPacket;

public class ShopScreen extends ChefScreen {
    private static final int PER = 6;
    private int page = 0;
    private final List<FancyButton> buy = new ArrayList<>();

    public ShopScreen() { super("Толян: магазин декора", 360, 250); }

    @Override protected void build() {
        buy.clear();
        for (int i = 0; i < PER; i++) {
            final int slot = i;
            int cx = x0 + 10 + (i % 3) * 114, cy = y0 + 34 + (i / 3) * 90;
            FancyButton b = btn(cx + 8, cy + 64, 90, 18, "Купить", () -> send(ActionPacket.BUY, page * PER + slot), Ui.GREEN);
            buy.add(b);
        }
        btn(x0 + 10, y0 + H - 28, 24, 18, "<", () -> { if (page > 0) page--; }, Ui.BLUE);
        btn(x0 + 38, y0 + H - 28, 24, 18, ">", () -> { if ((page + 1) * PER < Shop.ITEMS.size()) page++; }, Ui.BLUE);
        btn(x0 + W - 100, y0 + H - 28, 90, 18, "Закрыть", this::onClose, Ui.RED);
    }

    @Override protected void draw(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < PER; i++) {
            int idx = page * PER + i;
            FancyButton b = buy.get(i);
            int cx = x0 + 10 + (i % 3) * 114, cy = y0 + 34 + (i / 3) * 90;
            if (idx >= Shop.ITEMS.size()) { b.visible = false; continue; }
            b.visible = true;
            Shop.Entry e = Shop.ITEMS.get(idx);
            boolean locked = ClientStats.level < e.minLevel();
            b.active = !locked && ClientStats.money >= e.price();
            b.setMessage(Component.literal(locked ? "Ур. " + e.minLevel() : "Купить " + Ui.money(e.price())));
            Ui.card(g, cx, cy, 106, 86);
            g.pose().pushPose();
            g.pose().translate(cx + 37, cy + 6, 0);
            g.pose().scale(2f, 2f, 1f);
            g.renderItem(new ItemStack(e.item()), 0, 0);
            g.pose().popPose();
            String n = new ItemStack(e.item()).getHoverName().getString();
            if (Ui.font().width(n) > 98) n = Ui.font().plainSubstrByWidth(n, 92) + "…";
            g.drawCenteredString(Ui.font(), n + (e.count() > 1 ? " x" + e.count() : ""), cx + 53, cy + 42, locked ? Ui.DIM : Ui.TXT);
            g.drawCenteredString(Ui.font(), "+" + e.decor() + " декор", cx + 53, cy + 53, locked ? Ui.DIM : Ui.GREEN);
        }
        int pages = (Shop.ITEMS.size() + PER - 1) / PER;
        text(g, "Стр. " + (page + 1) + "/" + pages + "   Декор заведения: " + ClientStats.decor, x0 + 70, y0 + H - 24, Ui.DIM);
    }
}
