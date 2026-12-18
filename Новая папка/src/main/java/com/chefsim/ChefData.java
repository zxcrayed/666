package com.chefsim;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Сохраняемые данные игроков (деньги, уровень, репутация...). */
public class ChefData extends SavedData {
    public static class Stats {
        public long money;
        public int xp, level, rep = 50, stars, decor, served;
        public long buzzUntil;
        public BlockPos origin;
        public transient long nextSpawn;

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putLong("money", money); t.putInt("xp", xp); t.putInt("level", level);
            t.putInt("rep", rep); t.putInt("stars", stars); t.putInt("decor", decor);
            t.putInt("served", served); t.putLong("buzz", buzzUntil);
            if (origin != null) { t.putInt("ox", origin.getX()); t.putInt("oy", origin.getY()); t.putInt("oz", origin.getZ()); }
            return t;
        }
        static Stats load(CompoundTag t) {
            Stats s = new Stats();
            s.money = t.getLong("money"); s.xp = t.getInt("xp"); s.level = t.getInt("level");
            s.rep = t.getInt("rep"); s.stars = t.getInt("stars"); s.decor = t.getInt("decor");
            s.served = t.getInt("served"); s.buzzUntil = t.getLong("buzz");
            if (t.contains("ox")) s.origin = new BlockPos(t.getInt("ox"), t.getInt("oy"), t.getInt("oz"));
            return s;
        }
    }

    private final Map<UUID, Stats> map = new HashMap<>();

    public static ChefData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ChefData::load, ChefData::new, "chefsim");
    }

    public Stats of(UUID id) { return map.computeIfAbsent(id, k -> new Stats()); }
    public void put(UUID id, Stats s) { map.put(id, s); setDirty(); }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        map.forEach((id, s) -> { CompoundTag c = s.save(); c.putUUID("id", id); list.add(c); });
        tag.put("players", list);
        return tag;
    }

    public static ChefData load(CompoundTag tag) {
        ChefData d = new ChefData();
        ListTag list = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            d.map.put(c.getUUID("id"), Stats.load(c));
        }
        return d;
    }
}
