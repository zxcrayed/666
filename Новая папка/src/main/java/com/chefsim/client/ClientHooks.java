package com.chefsim.client;

import net.minecraft.client.Minecraft;
import com.chefsim.net.SyncPacket;

public final class ClientHooks {
    public static void apply(SyncPacket m) {
        ClientStats.money = m.money(); ClientStats.xp = m.xp(); ClientStats.level = m.level();
        ClientStats.rep = m.rep(); ClientStats.stars = m.stars(); ClientStats.decor = m.decor();
        ClientStats.served = m.served(); ClientStats.buzz = m.buzzSec();
        Minecraft mc = Minecraft.getInstance();
        switch (m.open()) {
            case 0 -> mc.setScreen(new RegisterScreen());
            case 1 -> mc.setScreen(new StationScreen());
            case 2 -> mc.setScreen(new ShopScreen());
            default -> {}
        }
    }
    private ClientHooks() {}
}
