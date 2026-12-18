package com.chefsim.world;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.chefsim.Content;
import com.chefsim.TolyanEntity;

/**
 * Процедурная генерация карты и всех стадий заведения.
 * Система координат: (0,0,0) = origin. Улица на юге (+Z), касса на (0,0,3) смотрит на юг.
 * Клиенты стоят на z=5. Лавка Толяна: x 22..28.
 */
public final class Builder {
    private static final Block[] WALL  = {Blocks.WHITE_CONCRETE, Blocks.SMOOTH_SANDSTONE, Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.QUARTZ_BLOCK};
    private static final Block[] ROOF  = {Blocks.LIGHT_GRAY_CONCRETE, Blocks.RED_TERRACOTTA, Blocks.DARK_OAK_PLANKS, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_BLACKSTONE};
    private static final Block[] FLOOR = {Blocks.SMOOTH_STONE, Blocks.SPRUCE_PLANKS, Blocks.POLISHED_ANDESITE, Blocks.WHITE_TERRACOTTA, Blocks.QUARTZ_BLOCK};
    private static final int[] HW = {3, 4, 5, 7, 8};
    private static final int[] ZB = {0, -2, -4, -6, -8};
    private static final int[] H  = {3, 4, 5, 6, 7};

    private final ServerLevel w;
    private final BlockPos o;
    private Builder(ServerLevel w, BlockPos o) { this.w = w; this.o = o; }

    private void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    private void set(int x, int y, int z, BlockState s) { w.setBlock(o.offset(x, y, z), s, 3); }
    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block b, int f) { fill(x1, y1, z1, x2, y2, z2, b.defaultBlockState(), f); }
    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s, int f) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    w.setBlock(o.offset(x, y, z), s, f);
    }

    private void tree(int x, int z) {
        for (int y = 0; y <= 4; y++) set(x, y, z, Blocks.OAK_LOG);
        BlockState leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dy = 3; dy <= 4; dy++)
            for (int dx = -2; dx <= 2; dx++)
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                    if (dx == 0 && dz == 0) continue;
                    set(x + dx, dy, z + dz, leaf);
                }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) set(x + dx, 5, z + dz, leaf);
    }

    /** Плоская площадь с дорогой, тротуарами, фонарями, деревьями и цветами. */
    public static void buildMap(ServerLevel w, BlockPos o) {
        Builder b = new Builder(w, o);
        int X1 = -24, X2 = 42, Z1 = -18, Z2 = 24;
        b.fill(X1, -8, Z1, X2, -2, Z2, Blocks.DIRT, 2);
        b.fill(X1, -1, Z1, X2, -1, Z2, Blocks.GRASS_BLOCK, 2);
        b.fill(X1, 0, Z1, X2, 14, Z2, Blocks.AIR, 2);
        b.fill(X1, -1, 11, X2, -1, 13, Blocks.STONE_BRICKS, 2);
        b.fill(X1, -1, 20, X2, -1, 22, Blocks.STONE_BRICKS, 2);
        b.fill(X1, -1, 14, X2, -1, 19, Blocks.GRAY_CONCRETE, 2);
        for (int x = X1; x <= X2; x++) if (Math.floorMod(x, 4) < 2) b.fill(x, -1, 16, x, -1, 17, Blocks.YELLOW_CONCRETE, 2);
        for (int x = -20; x <= 40; x += 10) {
            b.fill(x, 0, 12, x, 3, 12, Blocks.COBBLESTONE_WALL, 3);
            b.set(x, 4, 12, Blocks.LANTERN);
        }
        b.tree(-18, -12); b.tree(-18, 6); b.tree(16, -12); b.tree(34, -12); b.tree(38, 8); b.tree(-14, 8);
        Random r = new Random(o.asLong());
        for (int i = 0; i < 90; i++) {
            int x = X1 + r.nextInt(X2 - X1 + 1), z = Z1 + r.nextInt(10 - Z1);
            boolean plot = x >= -11 && x <= 11 && z >= -13;
            boolean stall = x >= 20 && x <= 30 && z >= -2;
            if (plot || stall) continue;
            b.set(x, 0, z, r.nextBoolean() ? Blocks.POPPY : r.nextBoolean() ? Blocks.DANDELION : Blocks.CORNFLOWER);
        }
    }

    /** Строит заведение нужного уровня (1..5) на участке. Касса и станция — на своих местах. */
    public static void buildStage(ServerLevel w, BlockPos o, int level) {
        Builder b = new Builder(w, o);
        int i = level - 1, hw = HW[i], zb = ZB[i], h = H[i];
        b.fill(-10, 0, -12, 10, 12, 10, Blocks.AIR, 2);
        b.fill(-10, -1, -12, 10, -1, 10, Blocks.GRASS_BLOCK, 2);

        // пол
        for (int x = -hw; x <= hw; x++)
            for (int z = zb; z <= 3; z++) {
                Block f = FLOOR[i];
                if (level == 4 && ((x + z) & 1) == 0) f = Blocks.BLACK_TERRACOTTA;
                if (level == 5 && ((x + z) & 1) == 0) f = Blocks.POLISHED_BLACKSTONE;
                b.set(x, -1, z, f);
            }
        // коробка здания
        b.fill(-hw, 0, zb, hw, h - 1, 3, WALL[i], 3);
        b.fill(-hw + 1, 0, zb + 1, hw - 1, h - 1, 2, Blocks.AIR, 3);
        b.fill(-hw, h, zb, hw, h, 3, ROOF[i], 3);
        // окна на фасаде и окно выдачи
        for (int x = -hw + 1; x <= hw - 1; x++)
            for (int y = 1; y <= h - 2; y++)
                b.set(x, y, 3, Math.abs(x) <= 1 ? Blocks.AIR : Blocks.GLASS_PANE);
        // боковые окна
        if (level >= 3) for (int z = zb + 2; z <= 1; z += 2) for (int y = 1; y <= h - 2; y++) {
            b.set(-hw, y, z, Blocks.GLASS_PANE); b.set(hw, y, z, Blocks.GLASS_PANE);
        }
        // дверной проём (запад)
        b.set(-hw, 0, 1, Blocks.AIR); b.set(-hw, 1, 1, Blocks.AIR);
        // навес
        for (int x = -hw; x <= hw; x++) b.set(x, h - 1, 4, ((x & 1) == 0) ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE);
        // касса и станция
        b.set(0, 0, 3, Content.REGISTER_BLOCK.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        b.set(-2, 0, 1, Content.STATION_BLOCK.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        // свет
        BlockState lan = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        b.set(-hw + 1, h - 1, 1, lan); b.set(hw - 1, h - 1, 1, lan);
        if (level >= 3) b.set(0, h - 1, zb + 2, lan);
        // цветы на подоконнике
        b.set(-(hw - 1), 0, 4, Blocks.POTTED_POPPY); b.set(hw - 1, 0, 4, Blocks.POTTED_CORNFLOWER);

        if (level == 1) { b.set(2, 0, 1, Blocks.BARREL); b.set(1, 0, 1, Blocks.CRAFTING_TABLE); }
        if (level >= 2) {
            // кухня у задней стены
            for (int x = -hw + 1; x <= hw - 1; x++) {
                if (x % 2 != 0) continue;
                b.set(x, 0, zb + 1, (x % 4 == 0)
                        ? Blocks.SMOKER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                        : Blocks.BARREL.defaultBlockState());
            }
            // терраса
            b.fill(-8, -1, 5, 8, -1, 10, Blocks.SPRUCE_PLANKS, 3);
            b.fill(-8, 0, 10, -3, 0, 10, Blocks.OAK_FENCE, 3);
            b.fill(3, 0, 10, 8, 0, 10, Blocks.OAK_FENCE, 3);
            b.fill(-8, 0, 6, -8, 0, 9, Blocks.OAK_FENCE, 3);
            b.fill(8, 0, 6, 8, 0, 9, Blocks.OAK_FENCE, 3);
            for (int sx = -1; sx <= 1; sx += 2) for (int tz = 7; tz <= 9; tz += 2) {
                int tx = sx * 6;
                b.set(tx, 0, tz, Blocks.OAK_FENCE); b.set(tx, 1, tz, Blocks.OAK_PRESSURE_PLATE);
            }
            b.set(-8, 1, 10, Blocks.LANTERN); b.set(8, 1, 10, Blocks.LANTERN);
        }
        if (level >= 3) {
            for (int z = zb + 2; z <= 0; z += 3) for (int sx = -1; sx <= 1; sx += 2) {
                int x = sx * (hw - 2);
                b.set(x, 0, z, Blocks.OAK_FENCE); b.set(x, 1, z, Blocks.OAK_PRESSURE_PLATE);
            }
            b.fill(0, 0, zb + 2, 0, 0, 2, Blocks.RED_CARPET, 3);
        }
        if (level >= 4) {
            for (int x = -hw + 1; x <= hw - 1; x += 2) b.set(x, 1, zb + 1, Blocks.FLOWER_POT);
        }
        if (level == 5) {
            for (int sx = -1; sx <= 1; sx += 2) {
                b.fill(sx * hw, 0, 3, sx * hw, h - 1, 3, Blocks.GOLD_BLOCK, 3);
                b.fill(sx * hw, 0, zb, sx * hw, h - 1, zb, Blocks.GOLD_BLOCK, 3);
            }
            int cz = zb / 2;
            b.set(0, h - 1, cz, Blocks.CHAIN); b.set(0, h - 2, cz, Blocks.CHAIN);
            b.set(0, h - 3, cz, lan);
        }
    }

    /** Лавка Толяна. open=false — решётка и красные огни, open=true — прилавок и зелёные огни. */
    public static void buildStall(ServerLevel w, BlockPos o, boolean open) {
        Builder b = new Builder(w, o);
        b.fill(21, 0, -1, 29, 5, 8, Blocks.AIR, 2);
        b.fill(22, -1, 0, 28, -1, 6, Blocks.SPRUCE_PLANKS, 3);
        b.fill(22, 0, 0, 28, 2, 6, Blocks.OAK_PLANKS, 3);
        b.fill(23, 0, 1, 27, 2, 5, Blocks.AIR, 3);
        b.fill(21, 3, -1, 29, 3, 7, Blocks.DARK_OAK_PLANKS, 3);
        for (int x = 23; x <= 27; x++) for (int y = 1; y <= 2; y++)
            b.set(x, y, 6, open ? Blocks.AIR : Blocks.IRON_BARS);
        for (int x = 23; x <= 27; x++) b.set(x, 0, 6, Blocks.OAK_PLANKS);
        b.set(24, 3, 7, open ? Blocks.LIME_CONCRETE : Blocks.RED_CONCRETE);
        b.set(26, 3, 7, open ? Blocks.LIME_CONCRETE : Blocks.RED_CONCRETE);
        b.set(25, 3, 7, open ? Blocks.GLOWSTONE : Blocks.COAL_BLOCK);
        BlockState lan = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        b.set(23, 2, 1, lan); b.set(27, 2, 1, lan);
        for (int x : new int[]{23, 24, 26, 27}) b.set(x, 0, 1, Blocks.BARREL);
        b.set(25, 0, 1, Blocks.BOOKSHELF); b.set(25, 1, 1, Blocks.BOOKSHELF);
    }

    public static void spawnTolyan(ServerLevel w, BlockPos o) {
        BlockPos p = o.offset(25, 0, 3);
        if (!w.getEntitiesOfClass(TolyanEntity.class, new AABB(p).inflate(10)).isEmpty()) return;
        TolyanEntity t = Content.TOLYAN.get().create(w);
        if (t == null) return;
        t.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0f, 0f);
        t.setYRot(0f);
        w.addFreshEntity(t);
    }
}
