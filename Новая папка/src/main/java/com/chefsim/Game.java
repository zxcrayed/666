package com.chefsim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PacketDistributor;
import com.chefsim.ChefData.Stats;
import com.chefsim.net.ActionPacket;
import com.chefsim.net.Net;
import com.chefsim.net.SyncPacket;
import com.chefsim.world.Builder;

/** Вся серверная логика: клиенты, оплата, готовка, улучшения, магазин. */
public final class Game {
    private static final String[] TOLYAN_LINES = {
        "Здарова, шеф! Декор — это половина звезды.",
        "Бери, не пожалеешь. Критики такое любят.",
        "Только для своих, по-братски. Ценник честный.",
        "Лампочки, картины, золото — всё есть, всё есть."};

    public static ChefData data(MinecraftServer s) { return ChefData.get(s); }
    public static Stats stats(ServerPlayer p) { return data(p.server).of(p.getUUID()); }

    private static void say(ServerPlayer p, Component c) { p.displayClientMessage(c, false); }
    private static void say(ServerPlayer p, String s) { say(p, Component.literal(s)); }

    public static void sync(ServerPlayer p, int open) {
        Stats s = stats(p);
        int buzz = (int) Math.max(0, (s.buzzUntil - p.serverLevel().getGameTime()) / 20);
        Net.CH.send(PacketDistributor.PLAYER.with(() -> p),
                new SyncPacket(s.money, s.xp, s.level, s.rep, s.stars, s.decor, s.served, buzz, open));
    }

    // ---------- открытие экранов ----------
    public static void open(ServerPlayer p, int screen) {
        if (stats(p).level <= 0) { say(p, "§eСначала начни игру: §f/chef newgame"); return; }
        sync(p, screen);
    }

    public static void openTolyan(ServerPlayer p) {
        Stats s = stats(p);
        if (s.level <= 0) { say(p, "§6Толян: §fТы кто вообще? Начни игру: /chef newgame"); return; }
        if (s.level < Rules.SHOP_LEVEL) {
            say(p, "§6Толян: §fЛавка закрыта, шеф. Подрасти до уровня «" + Rules.STAGE[Rules.SHOP_LEVEL - 1] + "» — тогда поговорим.");
            return;
        }
        say(p, "§6Толян: §f" + TOLYAN_LINES[p.getRandom().nextInt(TOLYAN_LINES.length)]);
        sync(p, 2);
    }

    // ---------- новая игра ----------
    public static void newGame(ServerPlayer p) {
        ServerLevel w = p.serverLevel();
        Stats s = new Stats();
        s.level = 1; s.money = 100; s.origin = p.blockPosition();
        data(p.server).put(p.getUUID(), s);
        Builder.buildMap(w, s.origin);
        Builder.buildStage(w, s.origin, 1);
        Builder.buildStall(w, s.origin, false);
        Builder.spawnTolyan(w, s.origin);
        p.teleportTo(s.origin.getX() + 0.5, s.origin.getY(), s.origin.getZ() + 1.5);
        say(p, "§6=== Chef Simulator ===");
        say(p, "§fТвой фудтрак готов! §eКасса§f — окно спереди, §eстанция§f — внутри слева.");
        say(p, "§fГотовь блюда на станции и вручай клиентам (ПКМ по клиенту с блюдом в руке).");
        say(p, "§7Лавка Толяна справа откроется на уровне «" + Rules.STAGE[Rules.SHOP_LEVEL - 1] + "».");
        sync(p, -1);
    }

    // ---------- действия из GUI ----------
    public static void action(ServerPlayer p, int a, int arg) {
        Stats s = stats(p);
        if (s.level <= 0 || s.origin == null || p.blockPosition().distSqr(s.origin) > 90 * 90) return;
        switch (a) {
            case ActionPacket.COOK -> cook(p, s, arg);
            case ActionPacket.UPGRADE -> upgrade(p, s);
            case ActionPacket.BUY -> buy(p, s, arg);
            default -> {}
        }
        data(p.server).setDirty();
        sync(p, -1);
    }

    private static void give(ServerPlayer p, ItemStack st) {
        if (!p.getInventory().add(st)) p.drop(st, false);
    }

    private static void cook(ServerPlayer p, Stats s, int idx) {
        if (idx < 0 || idx >= Dish.values().length) return;
        Dish d = Dish.values()[idx];
        if (d.tier > s.level) { say(p, "§cЭто блюдо откроется на уровне " + d.tier); return; }
        if (s.money < d.cost) { say(p, "§cНе хватает денег на продукты ($" + d.cost + ")"); return; }
        s.money -= d.cost;
        give(p, new ItemStack(Content.DISHES.get(d).get()));
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.6f, 1.2f);
    }

    private static void upgrade(ServerPlayer p, Stats s) {
        String err = Rules.upgradeError(s.level, s.xp, s.money, s.decor, s.rep);
        if (err != null) { say(p, "§c" + err); return; }
        s.money -= Rules.UP_COST[s.level - 1];
        s.level++;
        ServerLevel w = p.serverLevel();
        Builder.buildStage(w, s.origin, s.level);
        if (s.level >= Rules.SHOP_LEVEL) Builder.buildStall(w, s.origin, true);
        p.teleportTo(s.origin.getX() + 0.5, s.origin.getY(), s.origin.getZ() + 7.5);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("§6" + Rules.STAGE[s.level - 1])));
        String sub = "§eНовые блюда и клиенты!";
        if (s.level == Rules.SHOP_LEVEL) sub = "§eОткрылась лавка Толяна!";
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub)));
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1f);
    }

    private static void buy(ServerPlayer p, Stats s, int idx) {
        if (idx < 0 || idx >= Shop.ITEMS.size()) return;
        Shop.Entry e = Shop.ITEMS.get(idx);
        if (s.level < Rules.SHOP_LEVEL || s.level < e.minLevel()) { say(p, "§cЭто пока недоступно"); return; }
        if (s.money < e.price()) { say(p, "§cНе хватает денег"); return; }
        s.money -= e.price();
        s.decor += e.decor();
        give(p, new ItemStack(e.item(), e.count()));
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1f, 1f);
        say(p, "§6Толян: §fДержи! Декор заведения: §a" + s.decor);
    }

    // ---------- спавн клиентов ----------
    public static void tickSpawner(ServerPlayer p) {
        Stats s = stats(p);
        if (s.level <= 0 || s.origin == null) return;
        if (p.blockPosition().distSqr(s.origin) > 70 * 70) return;
        ServerLevel w = p.serverLevel();
        long now = w.getGameTime();
        if (now < s.nextSpawn) return;
        boolean buzz = now < s.buzzUntil;
        int interval = Math.max(120, 520 - s.level * 70);
        if (buzz) interval /= 2;
        s.nextSpawn = now + interval + w.random.nextInt(100);

        AABB box = new AABB(s.origin).inflate(70);
        List<CustomerEntity> cur = w.getEntitiesOfClass(CustomerEntity.class, box,
                c -> p.getUUID().equals(c.owner) && !c.leaving);
        if (cur.size() >= 2 + s.level) return;
        boolean[] used = new boolean[16];
        for (CustomerEntity c : cur) if (c.slot < 16) used[c.slot] = true;
        int slot = 0;
        while (slot < 15 && used[slot]) slot++;

        BlockPos sp = s.origin.offset(w.random.nextInt(33) - 16, 0, 21);
        if (!w.hasChunkAt(sp)) return;
        CustomerType t = pickType(s, w.random);
        Dish d = pickDish(s, t, w.random);
        CustomerEntity c = new CustomerEntity(Content.CUSTOMER.get(), w);
        c.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 180f, 0f);
        c.setup(t, d, p.getUUID(), s.origin, slot);
        w.addFreshEntity(c);
    }

    private static CustomerType pickType(Stats s, RandomSource r) {
        int total = 0;
        List<CustomerType> ok = new ArrayList<>();
        for (CustomerType t : CustomerType.values()) {
            if (t.minLevel > s.level) continue;
            if (t == CustomerType.MICHELIN && s.rep < 55) continue;
            ok.add(t); total += t.weight;
        }
        int roll = r.nextInt(total);
        for (CustomerType t : ok) { roll -= t.weight; if (roll < 0) return t; }
        return CustomerType.REGULAR;
    }

    private static Dish pickDish(Stats s, CustomerType t, RandomSource r) {
        List<Dish> pool = new ArrayList<>();
        for (Dish d : Dish.values()) {
            if (d.tier > s.level) continue;
            switch (t) {
                case STUDENT -> { if (d.tier <= 2) pool.add(d); }
                case VIP, CRITIC -> { if (d.tier >= Math.max(1, s.level - 1)) pool.add(d); }
                case MICHELIN -> { if (d.tier >= 4) pool.add(d); }
                default -> pool.add(d);
            }
        }
        if (pool.isEmpty()) for (Dish d : Dish.values()) if (d.tier <= s.level) pool.add(d);
        return pool.get(r.nextInt(pool.size()));
    }

    // ---------- обслуживание ----------
    private static MutableComponent dishName(Dish d) {
        return Component.translatable(Content.DISHES.get(d).get().getDescriptionId());
    }

    public static void serve(ServerPlayer p, CustomerEntity c, ItemStack held) {
        if (!p.getUUID().equals(c.owner)) { say(p, "§7Это клиент другого шефа."); return; }
        Dish d = Dish.of(held);
        if (d == null) {
            say(p, Component.literal("§e" + c.type.title + ": §fХочу ").append(dishName(c.dish).withStyle(net.minecraft.ChatFormatting.GOLD))
                    .append(Component.literal("§f. Приготовь на станции и вручи мне!")));
            return;
        }
        if (d != c.dish) {
            say(p, "§c" + c.type.title + ": «Это не то, что я заказывал!»");
            if (c.type.ordinal() >= CustomerType.CRITIC.ordinal()) c.patience -= 400;
            return;
        }
        Stats s = stats(p);
        double speed = 1 + 0.3 * Math.max(0, c.patience) / (double) c.maxPatience;
        double pay = d.price * c.type.mult * speed * (1 + (s.rep - 50) / 250.0);
        int repGain = c.type.rep;
        String note = "";
        switch (c.type) {
            case VIP -> { pay *= 1.25; note = " §6(чаевые)"; }
            case BLOGGER -> { s.buzzUntil = p.serverLevel().getGameTime() + 6000; note = " §d(сторис! поток гостей x2 на 5 мин)"; }
            case CRITIC -> {
                if (s.decor < Rules.CRITIC_DECOR) { pay *= 0.5; repGain = 0; note = " §7(скучный интерьер — загляни к Толяну)"; }
                else note = " §c(критик доволен)";
            }
            case MICHELIN -> {
                if (s.decor >= Rules.MICHELIN_DECOR && s.rep >= Rules.MICHELIN_REP) {
                    s.stars = Math.min(3, s.stars + 1); note = " §e★ Звезда Мишлен!";
                } else { pay *= 0.6; repGain = -5; note = " §c(нужны репутация 60+ и декор 40+)"; }
            }
            default -> {}
        }
        long money = Math.round(pay);
        s.money += money; s.xp += c.type.xp; s.served++;
        s.rep = Math.max(0, Math.min(100, s.rep + repGain));
        held.shrink(1);
        say(p, "§a+$" + money + " §7(" + c.type.title + ")" + note);
        if (s.level < Rules.MAX_LEVEL && s.xp >= Rules.XP_NEED[s.level - 1] && s.money >= Rules.UP_COST[s.level - 1])
            p.displayClientMessage(Component.literal("§6Можно улучшить заведение! Открой кассу."), true);
        ((ServerLevel) c.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, c.getX(), c.getY() + 1.8, c.getZ(), 8, 0.3, 0.3, 0.3, 0);
        c.level().playSound(null, c.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.1f);
        c.startLeave();
        data(p.server).setDirty();
        sync(p, -1);
    }

    public static void timeout(CustomerEntity c) {
        MinecraftServer srv = c.getServer();
        if (srv != null && c.owner != null) {
            ServerPlayer p = srv.getPlayerList().getPlayer(c.owner);
            if (p != null) {
                Stats s = stats(p);
                s.rep = Math.max(0, s.rep - c.type.penalty);
                data(srv).setDirty();
                say(p, "§c" + c.type.title + " ушёл, не дождавшись заказа! Репутация -" + c.type.penalty);
                sync(p, -1);
            }
        }
        ((ServerLevel) c.level()).sendParticles(ParticleTypes.ANGRY_VILLAGER, c.getX(), c.getY() + 1.8, c.getZ(), 4, 0.3, 0.3, 0.3, 0);
        c.startLeave();
    }

    private Game() {}
}
