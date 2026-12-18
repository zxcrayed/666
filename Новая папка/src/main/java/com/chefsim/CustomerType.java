package com.chefsim;

import net.minecraft.ChatFormatting;

public enum CustomerType {
    //        название        цвет                        ур. вес  множ. терп. опыт реп штраф скин      описание
    STUDENT ("Студент",       ChatFormatting.AQUA,         1, 25, 0.8,  60,  4,  1,  1, "student",  "Берёт дешёвое, платит мало, торопится."),
    REGULAR ("Гость",         ChatFormatting.GREEN,        1, 50, 1.0,  90,  6,  1,  2, "regular",  "Обычный клиент. Основа выручки."),
    BLOGGER ("Блогер",        ChatFormatting.LIGHT_PURPLE, 1, 10, 1.4,  75, 15,  3,  3, "blogger",  "Снимает сторис: 5 минут поток гостей x2."),
    VIP     ("VIP",           ChatFormatting.GOLD,         2,  8, 2.5,  70, 20,  3,  6, "vip",      "Заказывает дорогое, оставляет чаевые."),
    CRITIC  ("Критик",        ChatFormatting.RED,          3,  6, 2.0,  80, 30,  8,  8, "critic",   "Нужен интерьер (декор 15+), иначе платит вдвое меньше."),
    MICHELIN("Мишлен",        ChatFormatting.DARK_RED,     4,  3, 4.0, 100, 80, 10, 10, "michelin", "Даёт звезду при репутации 60+ и декоре 40+.");

    public final String title, skin, desc;
    public final ChatFormatting color;
    public final int minLevel, weight, patienceSec, xp, rep, penalty;
    public final double mult;

    CustomerType(String title, ChatFormatting color, int minLevel, int weight, double mult,
                 int patienceSec, int xp, int rep, int penalty, String skin, String desc) {
        this.title = title; this.color = color; this.minLevel = minLevel; this.weight = weight;
        this.mult = mult; this.patienceSec = patienceSec; this.xp = xp; this.rep = rep;
        this.penalty = penalty; this.skin = skin; this.desc = desc;
    }
}
