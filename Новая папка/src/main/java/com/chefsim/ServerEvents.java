package com.chefsim;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.chefsim.world.Builder;

public class ServerEvents {
    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer sp && sp.tickCount % 20 == 0)
            Game.tickSpawner(sp);
    }

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) Game.sync(sp, -1);
    }

    @SubscribeEvent
    public void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("chef")
            .then(Commands.literal("newgame").executes(c -> { Game.newGame(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("money").requires(s -> s.hasPermission(2))
                .then(Commands.argument("n", LongArgumentType.longArg()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Game.stats(p).money += LongArgumentType.getLong(c, "n");
                    Game.data(p.server).setDirty(); Game.sync(p, -1); return 1; })))
            .then(Commands.literal("xp").requires(s -> s.hasPermission(2))
                .then(Commands.argument("n", IntegerArgumentType.integer()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Game.stats(p).xp += IntegerArgumentType.getInteger(c, "n");
                    Game.data(p.server).setDirty(); Game.sync(p, -1); return 1; })))
            .then(Commands.literal("level").requires(s -> s.hasPermission(2))
                .then(Commands.argument("n", IntegerArgumentType.integer(1, 5)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    var s = Game.stats(p);
                    if (s.origin == null) return 0;
                    s.level = IntegerArgumentType.getInteger(c, "n");
                    Builder.buildStage(p.serverLevel(), s.origin, s.level);
                    Builder.buildStall(p.serverLevel(), s.origin, s.level >= Rules.SHOP_LEVEL);
                    Game.data(p.server).setDirty(); Game.sync(p, -1); return 1; }))));
    }
}
