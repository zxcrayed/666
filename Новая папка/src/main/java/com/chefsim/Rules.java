package com.chefsim;

/** Общие правила прогрессии (используются и клиентом, и сервером). */
public final class Rules {
    public static final String[] STAGE = {"Фудтрак", "Уличное кафе", "Бистро", "Ресторан", "Ресторан Мишлен"};
    /** Суммарный опыт, нужный чтобы перейти с уровня i+1 на i+2. */
    public static final int[] XP_NEED = {80, 250, 600, 1300};
    public static final int[] UP_COST = {300, 1200, 4000, 12000};
    public static final int SHOP_LEVEL = 2;      // с какого уровня открывается Толян
    public static final int MAX_LEVEL = 5;
    public static final int L5_DECOR = 60, L5_REP = 75;
    public static final int CRITIC_DECOR = 15, MICHELIN_DECOR = 40, MICHELIN_REP = 60;

    public static String upgradeError(int level, int xp, long money, int decor, int rep) {
        if (level >= MAX_LEVEL) return "Максимальный уровень";
        if (xp < XP_NEED[level - 1]) return "Не хватает опыта";
        if (money < UP_COST[level - 1]) return "Не хватает денег";
        if (level == 4 && decor < L5_DECOR) return "Нужен декор " + L5_DECOR + "+";
        if (level == 4 && rep < L5_REP) return "Нужна репутация " + L5_REP + "+";
        return null;
    }

    private Rules() {}
}
