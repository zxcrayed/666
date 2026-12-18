package com.chefsim.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.chefsim.Content;
import com.chefsim.Dish;
import com.chefsim.net.ActionPacket;

public class StationScreen extends ChefScreen {
    private int tier = 1;
    private final List<FancyButton> cookBtns = new ArrayList<>();

    public StationScreen() { super("Кухонная станция", 340, 200); tier = Math.max(1, ClientStats.level); }

    @Override protected void build() {
        cookBtns.clear();
        for (int t = 1; t <= 5; t++) {
            final int tt = t;
            FancyButton b = btn(x0 + 10 + (t - 1) * 62, y0 + 30, 58, 16, "Ур. " + t, () -> tier = tt, Ui.GOLD);
            b.active = true;
        }
        Dish[] ds = Dish.values();
        for (int i = 0; i < ds.length; i++) {
            final int idx = i;
            FancyButton b = btn(x0 + W - 100, 0, 88, 18, "Готовить", () -> send(ActionPacket.COOK, idx), Ui.GREEN);
            cookBtns.add(b);
        }
        btn(x0 + W - 100, y0 + H - 26, 90, 18, "Закрыть", this::onClose, Ui.RED);
    }

    @Override protected void draw(GuiGraphics g, int mx, int my) {
        Dish[] ds = Dish.values();
        int row = 0;
        boolean locked = tier > ClientStats.level;
        Ui.card(g, x0 + 10, y0 + 52, W - 20, 118);
        for (int i = 0; i < ds.length; i++) {
            FancyButton b = cookBtns.get(i);
            if (ds[i].tier != tier) { b.visible = false; continue; }
            b.visible = true;
            int y = y0 + 58 + row * 27;
            b.setY(y + 3);
            b.active = !locked && ClientStats.money >= ds[i].cost;
            g.renderItem(new ItemStack(Content.DISHES.get(ds[i]).get()), x0 + 18, y + 4);
            String name = new ItemStack(Content.DISHES.get(ds[i]).get()).getHoverName().getString();
            text(g, name, x0 + 42, y + 2, locked ? Ui.DIM : Ui.TXT);
            text(g, locked ? "Откроется на уровне " + tier : "Продажа $" + ds[i].price + "  •  продукты $" + ds[i].cost,
                    x0 + 42, y + 13, locked ? Ui.DIM : Ui.GREEN);
            row++;
        }
        text(g, "Готовое блюдо попадёт в инвентарь. ПКМ по клиенту — выдать заказ.", x0 + 10, y0 + 176, Ui.DIM);
    }
}
