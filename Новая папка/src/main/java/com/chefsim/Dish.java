package com.chefsim;

import net.minecraft.world.item.ItemStack;

/** Все блюда. tier = уровень заведения, на котором блюдо открывается. */
public enum Dish {
    HOTDOG("hotdog",1,12,4),
    FRIES("fries",1,10,3),
    LEMONADE("lemonade",1,8,2),
    BURGER("burger",2,25,8),
    PIZZA("pizza",2,32,10),
    SANDWICH("sandwich",2,20,6),
    PASTA("pasta",3,55,18),
    STEAK("steak",3,80,28),
    CREAM_SOUP("cream_soup",3,45,12),
    SUSHI("sushi",4,120,40),
    LOBSTER("lobster",4,180,60),
    DUCK("duck",4,150,50),
    TIRAMISU("tiramisu",4,90,25),
    WAGYU("wagyu",5,400,130),
    TRUFFLE("truffle",5,320,100),
    GOLD_DESSERT("gold_dessert",5,600,200);

    public final String id;
    public final int tier, price, cost;

    Dish(String id, int tier, int price, int cost) {
        this.id = id; this.tier = tier; this.price = price; this.cost = cost;
    }

    public static Dish of(ItemStack st) {
        return st.getItem() instanceof DishItem di ? di.dish : null;
    }
}
