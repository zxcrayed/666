package com.chefsim;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Толян — продавец декора. Стоит в своей лавке, открывается не сразу. */
public class TolyanEntity extends PathfinderMob {
    public TolyanEntity(EntityType<TolyanEntity> t, Level l) {
        super(t, l);
        setInvulnerable(true);
        setPersistenceRequired();
        setCustomName(Component.literal("Толян").withStyle(net.minecraft.ChatFormatting.GOLD));
        setCustomNameVisible(true);
    }

    public static AttributeSupplier attrs() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.0).build();
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8f));
    }

    @Override public boolean isPushable() { return false; }
    @Override public void push(double x, double y, double z) {}

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (h == InteractionHand.MAIN_HAND && p instanceof ServerPlayer sp) Game.openTolyan(sp);
        return InteractionResult.SUCCESS;
    }
}
