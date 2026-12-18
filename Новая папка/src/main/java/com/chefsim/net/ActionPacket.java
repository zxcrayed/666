package com.chefsim.net;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import com.chefsim.Game;

/** Клиент -> сервер: 0 = приготовить блюдо, 1 = улучшить заведение, 2 = купить декор. */
public record ActionPacket(int action, int arg) {
    public static final int COOK = 0, UPGRADE = 1, BUY = 2;
    public void encode(FriendlyByteBuf b) { b.writeInt(action); b.writeInt(arg); }
    public static ActionPacket decode(FriendlyByteBuf b) { return new ActionPacket(b.readInt(), b.readInt()); }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        ctx.get().enqueueWork(() -> { if (p != null) Game.action(p, action, arg); });
        ctx.get().setPacketHandled(true);
    }
}
