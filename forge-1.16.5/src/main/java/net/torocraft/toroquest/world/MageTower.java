package net.torocraft.toroquest.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.tileentity.MobSpawnerTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.ModEntities;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The original mage tower: a quartz cylinder, nether-brick floors, a spiral stair
 * around a quartz column, a glowstone helix, chests, spawners, and a mage on the roof floor.
 * The original block picker always used the first option, so the materials are fixed.
 */
public final class MageTower {
    private static final BlockState WALL = Blocks.QUARTZ_BLOCK.defaultBlockState();
    private static final BlockState WALL_RARE = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
    private static final BlockState FLOOR = Blocks.NETHER_BRICKS.defaultBlockState();
    private static final BlockState GLOW = Blocks.GLOWSTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private MageTower() {}

    /** @return the tower base, or null when the ground is too steep, wet, or short of sky */
    @Nullable
    public static BlockPos generate(ServerWorld level, BlockPos pos) {
        Random rand = level.random;
        int radius = 7 + rand.nextInt(12);
        int floors = 3 + rand.nextInt(7);
        int floorHeight = 5 + rand.nextInt(5);
        int height = floors * floorHeight + 2;
        BlockPos surface = findSurface(level, pos, radius, height);
        if (surface == null) return null;
        placeTower(level, rand, surface, radius, floorHeight, height);
        WorldGen.spawn(level, ModEntities.MAGE.get(), surface.offset(3, floors * floorHeight + 1, 3), null);
        return surface;
    }

    @Nullable
    private static BlockPos findSurface(ServerWorld level, BlockPos start, int radius, int height) {
        int minY = level.getMaxBuildHeight();
        int maxY = 0;
        int radiusSquared = radius * radius;
        int limit = level.getMaxBuildHeight() - 1;
        for (int x = -radius - 1; x <= radius + 1; x++) {
            for (int z = -radius - 1; z <= radius + 1; z++) {
                if (x * x + z * z > radiusSquared - 2) continue;
                int verticalSpace = 0;
                boolean found = false;
                for (int y = limit; y > 0; y--) {
                    BlockState state = level.getBlockState(new BlockPos(start.getX() + x, y, start.getZ() + z));
                    if (isLiquid(state)) return null;
                    if (isGround(state)) {
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                        if (verticalSpace < height) return null;
                        found = true;
                        break;
                    }
                    verticalSpace++;
                }
                if (!found) return null;
            }
        }
        if (maxY - minY > 4) return null;
        return new BlockPos(start.getX(), minY, start.getZ());
    }

    private static void placeTower(ServerWorld level, Random rand, BlockPos pos, int radius, int floorHeight, int height) {
        int radiusSquared = radius * radius;
        int innerRadiusSquared = (radius - 2) * radius;
        List<BlockPos> spawners = new ArrayList<BlockPos>();
        for (int y = 0; y < 6; y++) {
            for (int x = -radius - 1; x <= radius + 1; x++) {
                for (int z = -radius - 1; z <= radius + 1; z++) {
                    placeBlock(level, rand, pos, spawners, radius, floorHeight, height, radiusSquared, innerRadiusSquared, y, x, z);
                }
            }
        }
        for (int y = 6; y < height; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    placeBlock(level, rand, pos, spawners, radius, floorHeight, height, radiusSquared, innerRadiusSquared, y, x, z);
                }
            }
        }
        for (BlockPos spawner : spawners) {
            placeSpawner(level, pos.offset(spawner), randomMob(rand));
        }
    }

    private static void placeBlock(ServerWorld level, Random rand, BlockPos pos, List<BlockPos> spawners,
                                   int radius, int floorHeight, int height, int radiusSquared, int innerRadiusSquared,
                                   int y, int x, int z) {
        int magSq = x * x + z * z;
        BlockState block = null;
        if (!isOutside(radiusSquared, magSq, y, height)) {
            block = blockAt(rand, spawners, radius, floorHeight, height, innerRadiusSquared, magSq, y, x, z);
        } else if (y == 0) {
            block = MOSSY;
        }
        if (isDoorway(radius, x, y, z)) {
            block = doorway(x, y, z);
        }
        if (block == null) return;
        BlockPos at = pos.offset(x, y, z);
        level.setBlock(at, block, 2);
        if (block.getBlock() == Blocks.CHEST) {
            TileEntity tile = level.getBlockEntity(at);
            if (tile instanceof LockableLootTileEntity) {
                ((LockableLootTileEntity) tile).setLootTable(net.minecraft.loot.LootTables.END_CITY_TREASURE, level.random.nextLong());
            }
        }
    }

    private static BlockState blockAt(Random rand, List<BlockPos> spawners, int radius, int floorHeight, int height,
                                      int innerRadiusSquared, int magSq, int y, int x, int z) {
        BlockState block = AIR;
        if (y % floorHeight == 0) block = FLOOR;
        if (magSq >= innerRadiusSquared) block = wall(rand, y, x, z);
        if (isChest(rand, radius, floorHeight, height, x, y, z)) block = chest(x, z);
        if (Math.abs(x) < 2 && Math.abs(z) < 2) block = stair(height, y, x, z);
        if (isSpawner(radius, floorHeight, x, y, z)) spawners.add(new BlockPos(x, y, z));
        return block;
    }

    private static BlockState wall(Random rand, int y, int x, int z) {
        if (isHelix(y, x, z)) return GLOW;
        return rand.nextInt(100) > 10 ? WALL : WALL_RARE;
    }

    private static BlockState doorway(int x, int y, int z) {
        if (y == 5 || y == 0) return WALL;
        if (Math.abs(x) == 2 || Math.abs(z) == 2) return WALL;
        return AIR;
    }

    private static BlockState chest(int x, int z) {
        Direction facing;
        if (x > 1) facing = Direction.WEST;
        else if (x < -1) facing = Direction.EAST;
        else if (z > 1) facing = Direction.NORTH;
        else if (z < -1) facing = Direction.SOUTH;
        else return AIR;
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
    }

    /** Spiral around the center column. 1.12 stair meta 0 east, 1 west, 2 south, 3 north. */
    private static BlockState stair(int height, int y, int x, int z) {
        if (y > height - 2) return AIR;
        if (y < 1) return MOSSY;
        if (x == 0 && z == 0) return WALL;
        int turn = (y + 1) % 4;
        if (turn == 0 && x == 1 && z == 0) return quartzStairs(Direction.SOUTH);
        if (turn == 0 && x == 1 && z == 1) return WALL;
        if (turn == 1 && x == 0 && z == 1) return quartzStairs(Direction.WEST);
        if (turn == 1 && x == -1 && z == 1) return WALL;
        if (turn == 2 && x == -1 && z == 0) return quartzStairs(Direction.NORTH);
        if (turn == 2 && x == -1 && z == -1) return WALL;
        if (turn == 3 && x == 0 && z == -1) return quartzStairs(Direction.EAST);
        if (turn == 3 && x == 1 && z == -1) return WALL;
        return AIR;
    }

    private static BlockState quartzStairs(Direction facing) {
        return Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairsBlock.FACING, facing);
    }

    private static boolean isChest(Random rand, int radius, int floorHeight, int height, int x, int y, int z) {
        if (y < height - 4 && rand.nextInt(10) > 1) return false;
        if (y % floorHeight != 1) return false;
        return (Math.abs(x) == radius - 2 && z == 0) || (Math.abs(z) == radius - 2 && x == 0);
    }

    private static boolean isSpawner(int radius, int floorHeight, int x, int y, int z) {
        if (y % floorHeight != floorHeight - 2) return false;
        int reach = radius - radius / 2;
        return (Math.abs(x) == reach && z == 0) || (Math.abs(z) == reach && x == 0);
    }

    private static boolean isDoorway(int radius, int x, int y, int z) {
        if (y < 0 || y >= 6) return false;
        int xm = Math.abs(x);
        int zm = Math.abs(z);
        return (xm <= 2 && zm >= radius - 2) || (zm <= 2 && xm >= radius - 2);
    }

    /** Lower floors stay inside the circle. The top three layers flare outward into a cap. */
    private static boolean isOutside(int radiusSquared, int magSq, int y, int height) {
        if (y < height - 3) return magSq > radiusSquared - 2;
        return magSq > radiusSquared + 25;
    }

    private static boolean isHelix(int y, int x, int z) {
        int angle = (int) Math.round(angle(x, z));
        int yAdj = (y * 16) % 360;
        return close(yAdj, angle, 20) || close(yAdj, coAngle(angle), 20);
    }

    private static int coAngle(int angle) {
        int a = angle - 180;
        return a < 0 ? a + 360 : a;
    }

    private static boolean close(int a, int b, int tolerance) {
        return Math.abs(a - b) <= tolerance;
    }

    private static double angle(int x, int z) {
        double degrees = Math.toDegrees(Math.atan2(z, x));
        return degrees < 0 ? degrees + 360 : degrees;
    }

    private static boolean isLiquid(BlockState state) {
        return state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }

    private static boolean isGround(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.getBlock() instanceof BushBlock) return false;
        return state.canOcclude();
    }

    private static EntityType<?> randomMob(Random rand) {
        switch (rand.nextInt(7)) {
            case 0: return EntityType.CAVE_SPIDER;
            case 1: return EntityType.BLAZE;
            case 2: return EntityType.SKELETON;
            case 3: return EntityType.SPIDER;
            case 5: return EntityType.ZOMBIE;
            case 6: return EntityType.ZOMBIFIED_PIGLIN;
            default: return EntityType.ZOMBIE;
        }
    }

    private static void placeSpawner(ServerWorld level, BlockPos pos, EntityType<?> mob) {
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
        TileEntity tile = level.getBlockEntity(pos);
        if (tile instanceof MobSpawnerTileEntity) {
            ((MobSpawnerTileEntity) tile).getSpawner().setEntityId(mob);
        }
    }
}
