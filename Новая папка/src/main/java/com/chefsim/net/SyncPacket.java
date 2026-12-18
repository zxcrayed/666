package com.chefsim.net;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.chefsim.client.ClientHooks;

/** Сервер -> клиент: актуальная статистика + (опционально) открыть экран. */
public record SyncPacket(long money, int xp, int level, int rep, int stars, int decor, int served, int buzzSec, int open) {
    public void encode(FriendlyByteBuf b) {
        b.writeLong(money); b.writeInt(xp); b.writeInt(level); b.writeInt(rep); b.writeInt(stars);
        b.writeInt(decor); b.writeInt(served); b.writeInt(buzzSec); b.writeInt(open);
    }
    public static SyncPacket decode(FriendlyByteBuf b) {
        return new SyncPacket(b.readLong(), b.readInt(), b.readInt(), b.readInt(), b.readInt(),
                b.readInt(), b.readInt(), b.readInt(), b.readInt());
    }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.apply(this)));
        ctx.get().setPacketHandled(true);
    }
}
