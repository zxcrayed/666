package com.chefsim;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Ассортимент магазина декора у Толяна. */
public final class Shop {
    public record Entry(Item item, int count, int price, int decor, int minLevel) {}

    public static final List<Entry> ITEMS = List.of(
        new Entry(Items.FLOWER_POT, 1, 15, 1, 2),
        new Entry(Items.CANDLE, 2, 12, 1, 2),
        new Entry(Items.RED_CARPET, 4, 16, 1, 2),
        new Entry(Items.LANTERN, 2, 24, 1, 2),
        new Entry(Items.ITEM_FRAME, 1, 25, 1, 2),
        new Entry(Items.PAINTING, 1, 40, 2, 2),
        new Entry(Items.BOOKSHELF, 1, 60, 2, 3),
        new Entry(Items.WHITE_BANNER, 1, 70, 3, 3),
        new Entry(Items.ARMOR_STAND, 1, 80, 3, 3),
        new Entry(Items.BELL, 1, 120, 4, 3),
        new Entry(Items.JUKEBOX, 1, 200, 5, 3),
        new Entry(Items.SEA_LANTERN, 2, 250, 5, 4),
        new Entry(Items.END_ROD, 4, 150, 4, 4),
        new Entry(Items.NOTE_BLOCK, 1, 350, 6, 4),
        new Entry(Items.AMETHYST_CLUSTER, 1, 300, 6, 4),
        new Entry(Items.GOLD_BLOCK, 1, 600, 8, 4),
        new Entry(Items.ENCHANTING_TABLE, 1, 900, 10, 4),
        new Entry(Items.BEACON, 1, 2500, 15, 5),
        new Entry(Items.NETHERITE_BLOCK, 1, 5000, 25, 5),
        new Entry(Items.DRAGON_HEAD, 1, 3500, 20, 5)
    );
    private Shop() {}
}
