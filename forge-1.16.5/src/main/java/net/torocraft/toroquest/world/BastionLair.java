package net.torocraft.toroquest.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.ModEntities;

import javax.annotation.Nullable;

/** The original bastion: a buried diamond chamber and four stair towers that reach the surface. */
public final class BastionLair {
    private static final int WIDTH = 40;
    private static final int HEIGHT = 25;
    private static final int WALK = HEIGHT - 10;

    private BastionLair() {}

    /** @return a surface entrance, or null when the site is water and nothing was built */
    @Nullable
    public static BlockPos generate(ServerWorld level, BlockPos pos) {
        BlockPos origin = findOrigin(level, pos);
        if (origin == null) return null;
        chamber(level, origin);
        BlockPos entrance = entrance(level, origin.offset(WIDTH + 2, WALK, 0), Direction.WEST);
        entrance(level, origin.offset(0, WALK, -WIDTH - 2), Direction.NORTH);
        entrance(level, origin.offset(0, WALK, WIDTH + 2), Direction.SOUTH);
        entrance(level, origin.offset(-WIDTH - 2, WALK, 0), Direction.EAST);
        WorldGen.spawn(level, ModEntities.BAS.get(), origin.offset(0, WALK + 1, 0), null);
        return entrance;
    }

    @Nullable
    private static BlockPos findOrigin(ServerWorld level, BlockPos pos) {
        BlockPos east = solid(level, pos.offset(WIDTH, 0, 0));
        BlockPos north = solid(level, pos.offset(0, 0, -WIDTH));
        BlockPos south = solid(level, pos.offset(0, 0, WIDTH));
        BlockPos west = solid(level, pos.offset(-WIDTH, 0, 0));
        if (east == null || north == null || south == null || west == null) return null;
        BlockPos low = east;
        if (north.getY() < low.getY()) low = north;
        if (south.getY() < low.getY()) low = south;
        if (west.getY() < low.getY()) low = west;
        return new BlockPos(low.getX(), Math.max(5, low.getY() - 50), low.getZ());
    }

    @Nullable
    private static BlockPos solid(ServerWorld level, BlockPos start) {
        int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, start.getX(), start.getZ()) - 1;
        while (y > 1) {
            BlockState state = level.getBlockState(new BlockPos(start.getX(), y, start.getZ()));
            if (!state.getFluidState().isEmpty()) return null;
            if (isGround(state)) return new BlockPos(start.getX(), y, start.getZ());
            y--;
        }
        return null;
    }

    private static boolean isGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) return false;
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) return false;
        return state.getMaterial().isSolid();
    }

    private static void chamber(ServerWorld level, BlockPos origin) {
        BlockPos.Mutable at = new BlockPos.Mutable();
        for (int y = 0; y <= HEIGHT; y++) {
            for (int x = -WIDTH; x <= WIDTH; x++) {
                for (int z = -WIDTH; z <= WIDTH; z++) {
                    BlockState state = chamberBlock(level, x, y, z);
                    if (state == null) continue;
                    at.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    level.setBlock(at, state, 2);
                    if (state.getBlock() == Blocks.CHEST) {
                        if (level.getBlockEntity(at) instanceof LockableLootTileEntity) {
                            ((LockableLootTileEntity) level.getBlockEntity(at)).setLootTable(net.minecraft.loot.LootTables.END_CITY_TREASURE, level.random.nextLong());
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private static BlockState chamberBlock(ServerWorld level, int x, int y, int z) {
        int radiusSq = x * x + z * z;
        if (Math.abs(x) + Math.abs(z) > WIDTH + 4) return null;
        if (Math.abs(x) + Math.abs(z) == WIDTH + 4 || y == HEIGHT) return Blocks.STONE.defaultBlockState();
        if (y == 0) return Blocks.DIRT.defaultBlockState();
        if (y <= WALK && radiusSq < 55) {
            if (y < WALK) {
                return y == 1 && x == 0 && z == 0 ? chest(level) : Blocks.DIRT.defaultBlockState();
            }
            return radiusSq > 45 ? Blocks.POLISHED_DIORITE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
        }
        if (y == WALK && (Math.abs(x) < 4 || Math.abs(z) < 4)) {
            return walkwayEdge(x, z) ? Blocks.POLISHED_DIORITE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
        }
        if (y == WALK + 1 && walkwayEdge(x, z) && (x % 6 == 0 || z % 6 == 0) && (Math.abs(x) > 4 || Math.abs(z) > 4)) {
            return Blocks.REDSTONE_TORCH.defaultBlockState();
        }
        if (walkwaySupport(x, y, z)) return Blocks.DIRT.defaultBlockState();
        if (y == 1 && level.random.nextInt(400) == 0) return chest(level);
        return Blocks.AIR.defaultBlockState();
    }

    private static boolean walkwayEdge(int x, int z) {
        if (Math.abs(x) <= 3 && Math.abs(z) <= 3) return false;
        return Math.abs(x) == 3 || Math.abs(z) == 3;
    }

    private static boolean walkwaySupport(int x, int y, int z) {
        if (y >= WALK || y < WALK - 5) return false;
        if (!(Math.abs(x) < 4 || Math.abs(z) < 4)) return false;
        int under = WALK - y;
        if (under > 5 || under < 1) return false;
        return Math.min(Math.abs(z), Math.abs(x)) + under < 5;
    }

    private static final Direction[] FACINGS = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    private static BlockState chest(ServerWorld level) {
        return Blocks.CHEST.defaultBlockState().setValue(net.minecraft.block.ChestBlock.FACING, FACINGS[level.random.nextInt(FACINGS.length)]);
    }

    private static BlockPos entrance(ServerWorld level, BlockPos origin, Direction facing) {
        int surface = solidY(level, origin.getX(), origin.getZ()) - origin.getY();
        if (surface < 5) surface = 5;
        int radiusSq = 25;
        int inner = 20;
        BlockPos.Mutable at = new BlockPos.Mutable();
        for (int y = -20; y <= surface + 5; y++) {
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    int mag = x * x + z * z;
                    BlockState state = entranceBlock(x, y, z, mag, radiusSq, inner, surface, facing);
                    if (state == null) continue;
                    at.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    level.setBlock(at, state, 2);
                }
            }
        }
        return new BlockPos(origin.getX(), origin.getY() + surface, origin.getZ());
    }

    private static int solidY(ServerWorld level, int x, int z) {
        int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        while (y > 1 && !isGround(level.getBlockState(new BlockPos(x, y, z))) && level.getFluidState(new BlockPos(x, y, z)).isEmpty()) {
            y--;
        }
        return Math.max(y, 1);
    }

    @Nullable
    private static BlockState entranceBlock(int x, int y, int z, int mag, int radiusSq, int inner, int surface, Direction facing) {
        if (mag > radiusSq + 5) return null;
        if (Math.abs(x) < 2 && Math.abs(z) < 2) return stair(x, y, z, surface);
        if (opening(x, y, z, facing)) return Blocks.AIR.defaultBlockState();
        if (mag >= inner && y <= surface + 1) return Blocks.STONE_BRICKS.defaultBlockState();
        if ((y < surface && y % 8 == 0) || y == surface) return Blocks.STONE.defaultBlockState();
        return Blocks.AIR.defaultBlockState();
    }

    private static boolean opening(int x, int y, int z, Direction facing) {
        if (y > 5 || y < 1) return false;
        switch (facing) {
            case EAST: return x > 2;
            case NORTH: return z > 2;
            case SOUTH: return z < -2;
            case WEST: return x < -2;
            default: return false;
        }
    }

    private static BlockState stair(int x, int y, int z, int surface) {
        if (y > surface) return Blocks.AIR.defaultBlockState();
        if (y < 1 || (x == 0 && z == 0)) return Blocks.STONE.defaultBlockState();
        // 1.12 stair meta: 0 east, 1 west, 2 south, 3 north. The step faces the corner block so you can walk up it.
        switch (Math.floorMod(y + 1, 4)) {
            case 0:
                if (x == 1 && z == 0) return brickStair(Direction.SOUTH);
                if (x == 1 && z == 1) return Blocks.STONE_BRICKS.defaultBlockState();
                break;
            case 1:
                if (x == 0 && z == 1) return brickStair(Direction.WEST);
                if (x == -1 && z == 1) return Blocks.STONE_BRICKS.defaultBlockState();
                break;
            case 2:
                if (x == -1 && z == 0) return brickStair(Direction.NORTH);
                if (x == -1 && z == -1) return Blocks.STONE_BRICKS.defaultBlockState();
                break;
            case 3:
                if (x == 0 && z == -1) return brickStair(Direction.EAST);
                if (x == 1 && z == -1) return Blocks.STONE_BRICKS.defaultBlockState();
                break;
            default:
                break;
        }
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState brickStair(Direction facing) {
        return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairsBlock.FACING, facing);
    }
}
