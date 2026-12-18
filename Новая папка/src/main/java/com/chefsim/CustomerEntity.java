package com.chefsim;

import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Клиент заведения. Приходит с улицы, встаёт в очередь у кассы, ждёт заказ. */
public class CustomerEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> TYPE =
            SynchedEntityData.defineId(CustomerEntity.class, EntityDataSerializers.INT);

    public UUID owner;
    public BlockPos origin;
    public CustomerType type = CustomerType.REGULAR;
    public Dish dish = Dish.HOTDOG;
    public int slot, patience, maxPatience;
    public boolean leaving;
    private int leaveTicks;

    public CustomerEntity(EntityType<CustomerEntity> t, Level l) {
        super(t, l);
        setInvulnerable(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier attrs() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.28).build();
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6f));
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TYPE, 0);
    }

    public int getTypeIndex() { return entityData.get(TYPE); }

    public void setup(CustomerType t, Dish d, UUID owner, BlockPos origin, int slot) {
        this.type = t; this.dish = d; this.owner = owner; this.origin = origin; this.slot = slot;
        entityData.set(TYPE, t.ordinal());
        maxPatience = (t.patienceSec + 25) * 20;
        patience = maxPatience;
        refreshName();
    }

    public BlockPos stand() {
        int dx = ((slot + 1) / 2) * (slot % 2 == 0 ? 1 : -1) * 2;
        return origin.offset(dx, 0, 5);
    }

    private void refreshName() {
        int sec = Math.max(0, patience / 20);
        ChatFormatting tc = sec > 25 ? ChatFormatting.GREEN : sec > 10 ? ChatFormatting.YELLOW : ChatFormatting.RED;
        MutableComponent n = Component.literal("[" + type.title + "] ").withStyle(type.color)
                .append(Component.literal("хочет ").withStyle(ChatFormatting.WHITE))
                .append(Component.translatable(Content.DISHES.get(dish).get().getDescriptionId()).withStyle(ChatFormatting.GOLD))
                .append(Component.literal("  " + sec + "с").withStyle(tc));
        setCustomName(n);
        setCustomNameVisible(true);
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (owner == null || origin == null) { discard(); return; }   // после перезагрузки мира
        if (leaving) {
            if (++leaveTicks > 300) discard();
            else if (leaveTicks % 20 == 0 && getNavigation().isDone()) walkOut();
            return;
        }
        patience--;
        if (tickCount % 20 == 0) {
            refreshName();
            BlockPos s = stand();
            if (distanceToSqr(s.getX() + 0.5, s.getY(), s.getZ() + 0.5) > 1.5) {
                getNavigation().moveTo(s.getX() + 0.5, s.getY(), s.getZ() + 0.5, 1.0);
            } else {
                getLookControl().setLookAt(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 3.5);
            }
        }
        if (patience <= 0) Game.timeout(this);
    }

    private void walkOut() {
        BlockPos t = origin.offset(random.nextInt(41) - 20, 0, 21);
        getNavigation().moveTo(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 1.1);
    }

    public void startLeave() {
        leaving = true;
        setCustomNameVisible(false);
        walkOut();
    }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (h != InteractionHand.MAIN_HAND || leaving) return InteractionResult.CONSUME;
        if (p instanceof ServerPlayer sp) Game.serve(sp, this, sp.getItemInHand(h));
        return InteractionResult.SUCCESS;
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }
}
