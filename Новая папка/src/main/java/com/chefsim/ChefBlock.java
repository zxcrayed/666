package com.chefsim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/** kind 0 = касса (управление заведением), kind 1 = кухонная станция (готовка). */
public class ChefBlock extends HorizontalDirectionalBlock {
    private final int kind;

    public ChefBlock(int kind) {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 1200f).sound(SoundType.METAL));
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public InteractionResult use(BlockState st, Level lvl, BlockPos pos, Player pl, InteractionHand h, BlockHitResult hit) {
        if (!lvl.isClientSide && pl instanceof ServerPlayer sp) Game.open(sp, kind);
        return InteractionResult.sidedSuccess(lvl.isClientSide);
    }
}
