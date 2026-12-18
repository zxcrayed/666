package com.chefsim;

import net.minecraft.world.item.Item;

public class DishItem extends Item {
    public final Dish dish;
    public DishItem(Dish dish) {
        super(new Item.Properties().stacksTo(16));
        this.dish = dish;
    }
}
