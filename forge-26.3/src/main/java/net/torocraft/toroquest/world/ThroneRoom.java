package net.torocraft.toroquest.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.entity.RainbowGuardEntity;

import javax.annotation.Nullable;

public final class ThroneRoom {
    private static final int WIDTH = 30;
    private static final int LENGTH = 85;
    private static final int HEIGHT = 16;

    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState BRICK = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState SLAB = Blocks.STONE_BRICK_SLAB.defaultBlockState();
    private static final BlockState TORCH = Blocks.TORCH.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final BlockState REDSTONE = Blocks.REDSTONE_BLOCK.defaultBlockState();
    private static final BlockState LAVA = Blocks.LAVA.defaultBlockState();
    private static final BlockState CARPET = Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState();
    private static final BlockState FENCE = Blocks.OAK_FENCE.defaultBlockState();

    private ThroneRoom() {}

    /** @return the entrance, or null when the site is water */
    @Nullable
    public static BlockPos generate(ServerLevel level, BlockPos pos) {
        int columns = (WIDTH + 1) * (LENGTH + 1);
        int[] column = new int[columns];
        int[] heights = new int[columns];
        int n = 0;
        int index = 0;
        for (int x = 0; x <= WIDTH; x++) {
            for (int z = 0; z <= LENGTH; z++) {
                int surface = surfaceY(level, pos.getX() + x, pos.getZ() + z);
                column[index++] = surface;
                if (surface > 0) heights[n++] = surface;
            }
        }
        if (n < columns / 2) return null;
        java.util.Arrays.sort(heights, 0, n);
        int lowest = heights[0];
        int originY = Math.max(5, lowest - 4 - HEIGHT);
        int maxY = level.dimensionType().minY() + level.dimensionType().height();
        if (originY + HEIGHT >= maxY) originY = maxY - HEIGHT - 1;
        BlockPos origin = new BlockPos(pos.getX(), originY, pos.getZ());
        build(level, origin);
        support(level, pos, column, originY);
        BlockPos mouth = access(level, origin);
        WorldGen.spawn(level, ModEntities.RAINBOW_KING.get(), origin.offset(15, 7, LENGTH - 3), null);
        guard(level, origin, 13, 10);
        guard(level, origin, 17, 10);
        guard(level, origin, 13, 22);
        guard(level, origin, 17, 22);
        guard(level, origin, 13, 34);
        guard(level, origin, 17, 34);
        guard(level, origin, 13, 46);
        guard(level, origin, 17, 46);
        guard(level, origin, 13, 58);
        guard(level, origin, 17, 58);
        guard(level, origin, 13, 70);
        guard(level, origin, 17, 70);
        return mouth;
    }

    /** Open stone-brick stair cut from the grass down to the door. */
    private static BlockPos access(ServerLevel level, BlockPos origin) {
        int ox = origin.getX();
        int stand = origin.getY() + 4;
        int z = origin.getZ() - 1;
        BlockPos mouth = origin.offset(15, 4, 0);
        for (int step = 0; step < 64; step++) {
            int ground = 0;
            for (int x = 13; x <= 17; x++) {
                ground = Math.max(ground, surfaceY(level, ox + x, z));
            }
            int sky = Math.max(ground + 1, stand + 2);
            for (int x = 13; x <= 17; x++) {
                int wx = ox + x;
                if (x == 13 || x == 17) {
                    for (int y = stand - 2; y <= ground; y++) {
                        level.setBlock(new BlockPos(wx, y, z), BRICK, 2);
                    }
                    for (int y = Math.max(ground + 1, stand - 1); y <= sky; y++) {
                        level.setBlock(new BlockPos(wx, y, z), AIR, 2);
                    }
                } else {
                    for (int y = stand; y <= sky; y++) {
                        level.setBlock(new BlockPos(wx, y, z), AIR, 2);
                    }
                    BlockState stepBlock = step == 0 ? BRICK : stair(net.minecraft.core.Direction.NORTH, Half.BOTTOM);
                    level.setBlock(new BlockPos(wx, stand - 1, z), stepBlock, 2);
                    level.setBlock(new BlockPos(wx, stand - 2, z), BRICK, 2);
                }
            }
            if (step % 4 == 2 && stand < ground) {
                level.setBlock(new BlockPos(ox + 14, stand, z), Blocks.WALL_TORCH.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.EAST), 2);
            }
            mouth = new BlockPos(ox + 15, stand, z);
            if (ground > 0 && stand >= ground) {
                for (int x = 14; x <= 16; x++) {
                    BlockPos plant = new BlockPos(ox + x, ground, z - 1);
                    if (level.getBlockState(plant).getBlock() instanceof BushBlock) {
                        level.setBlock(plant, AIR, 2);
                    }
                }
                return mouth;
            }
            stand++;
            z--;
        }
        return mouth;
    }

    /** Stone under the floor, down to the real ground, so the hall does not hang over a ravine. */
    private static void support(ServerLevel level, BlockPos pos, int[] column, int floorY) {
        int index = 0;
        for (int x = 0; x <= WIDTH; x++) {
            for (int z = 0; z <= LENGTH; z++) {
                int surface = column[index++];
                if (surface < 0 || surface >= floorY) continue;
                int from = Math.max(surface, floorY - 48);
                for (int y = from; y < floorY; y++) {
                    level.setBlock(new BlockPos(pos.getX() + x, y, pos.getZ() + z), STONE, 2);
                }
            }
        }
    }

    /** Air-block Y just above the solid surface, walking through leaves and lava. -1 when the column has no ground. */
    private static int surfaceY(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int steps = 0;
        while (y > 1 && steps < 80) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.getFluidState().isEmpty() || state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.getBlock() instanceof BushBlock) {
                y--;
                steps++;
                continue;
            }
            if (state.isSolid()) return y + 1;
            y--;
            steps++;
        }
        return -1;
    }

    private static void guard(ServerLevel level, BlockPos origin, int x, int z) {
        RainbowGuardEntity guard = WorldGen.spawn(level, ModEntities.RAINBOW_GUARD.get(), origin.offset(x, 2, z), null);
        if (guard != null) guard.equipGuard();
    }

    private static void build(ServerLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = 0; y <= HEIGHT; y++) {
            for (int x = 0; x <= WIDTH; x++) {
                for (int z = 0; z <= LENGTH; z++) {
                    BlockState state = block(y, x, z);
                    at.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    level.setBlock(at, state, 2);
                }
            }
        }
    }

    private static BlockState block(int y, int x, int z) {
        BlockState state = AIR;
        if (wallOrFloor(y, x, z)) state = STONE;
        if (entranceBrick(y, x, z)) state = BRICK;
        if (entranceOpening(y, x, z)) state = AIR;
        if (z == 0 && y == 5 && (x == 13 || x == 17)) state = FENCE;
        if (z == 0 && y == 6 && (x == 13 || x == 17)) state = TORCH;
        if (z == 0 && y == 7 && x == 13) state = stair(net.minecraft.core.Direction.WEST, Half.TOP);
        if (z == 0 && y == 7 && x == 17) state = stair(net.minecraft.core.Direction.EAST, Half.TOP);
        if (lavaLamp(y, x, z)) state = y == 0 ? AIR : LAVA;
        if (torchGrid(y, x, z)) state = TORCH;
        if (aisleCarpet(y, x, z) || throneCarpet(y, x, z) || entranceCarpet(y, x, z)) state = CARPET;
        if (aisleEdge(y, x, z)) state = aisleTorch(z) ? BRICK : SLAB;
        if (y == 2 && (x == 13 || x == 17) && aisleTorch(z)) state = TORCH;
        if (entrancePlatform(y, x, z)) state = STONE;
        if (entranceStairsEast(y, x, z)) state = stair(net.minecraft.core.Direction.EAST, Half.BOTTOM);
        if (entranceStairsWest(y, x, z)) state = stair(net.minecraft.core.Direction.WEST, Half.BOTTOM);
        if (entranceStairsNorth(y, x, z)) state = stair(net.minecraft.core.Direction.NORTH, Half.BOTTOM);
        if (thronePlatform(y, x, z)) state = STONE;
        if (throneArms(y, x, z)) state = GOLD;
        if (throneBack(y, x, z)) state = REDSTONE;
        if (throneTorch(y, x, z) || entrancePlatformTorch(y, x, z)) state = TORCH;
        if (throneStairsNorth(y, x, z)) state = stair(net.minecraft.core.Direction.NORTH, Half.BOTTOM);
        if (throneStairsEast(y, x, z)) state = stair(net.minecraft.core.Direction.EAST, Half.BOTTOM);
        if (throneStairsWest(y, x, z)) state = stair(net.minecraft.core.Direction.WEST, Half.BOTTOM);
        if (throneStairsSouth(y, x, z)) state = stair(net.minecraft.core.Direction.SOUTH, Half.BOTTOM);
        if (throneDitch(y, x, z)) state = AIR;
        if (throneLava(y, x, z) || entranceLava(y, x, z)) state = LAVA;
        if (lavaCatcherLeft(y, x, z) || lavaCatcherRight(y, x, z)) state = stair(net.minecraft.core.Direction.NORTH, Half.TOP);
        if (lavaCatcherEast(y, x, z)) state = stair(net.minecraft.core.Direction.EAST, Half.TOP);
        if (lavaCatcherWest(y, x, z)) state = stair(net.minecraft.core.Direction.WEST, Half.TOP);
        return state;
    }

    private static BlockState stair(net.minecraft.core.Direction facing, Half half) {
        return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
    }

    private static boolean aisleEdge(int y, int x, int z) {
        return y == 1 && (x == 13 || x == 17) && z != 0 && z != LENGTH;
    }

    private static boolean aisleCarpet(int y, int x, int z) {
        return y == 1 && x > 13 && x < 17 && z != 0 && z != LENGTH;
    }

    private static boolean torchGrid(int y, int x, int z) {
        return y == 1 && (x == 2 || x == 8 || x == WIDTH - 2 || x == WIDTH - 8) && (z - 2) % 6 == 0;
    }

    private static boolean wallOrFloor(int y, int x, int z) {
        return x == 0 || x == WIDTH || y == 0 || y == HEIGHT || z == 0 || z == LENGTH;
    }

    private static boolean entranceBrick(int y, int x, int z) {
        return (z == 0 && (y == 3 || y == 8) && x >= 12 && x <= 18)
                || (z == 0 && (x == 12 || x == 18) && y >= 4 && y <= 7)
                || (z == 0 && (x == 13 || x == 17) && y == 4);
    }

    private static boolean entranceOpening(int y, int x, int z) {
        return z == 0 && y >= 4 && y <= 7 && x >= 14 && x <= 16;
    }

    private static boolean lavaLamp(int y, int x, int z) {
        return (y == 0 || y == HEIGHT) && (x == 5 || x == WIDTH - 5) && (z == 15 || z == 34 || z == 52 || z == 70);
    }

    private static boolean throneStairsSouth(int y, int x, int z) {
        return (y == 1 && z == LENGTH - 10 && x >= 12 && x <= 18)
                || (y == 2 && z == LENGTH - 9 && x >= 13 && x <= 17)
                || (y == 3 && z == LENGTH - 8 && x >= 14 && x <= 16)
                || (y == 4 && z == LENGTH - 5 && x >= 14 && x <= 16)
                || (y == 5 && z == LENGTH - 4 && x >= 14 && x <= 16);
    }

    private static boolean throneStairsWest(int y, int x, int z) {
        return (y == 1 && x == 19 && z <= LENGTH - 6 && z >= LENGTH - 10)
                || (y == 2 && x == 18 && z <= LENGTH - 7 && z >= LENGTH - 9)
                || (y == 3 && x == 17 && z <= LENGTH - 7 && z >= LENGTH - 8);
    }

    private static boolean throneStairsEast(int y, int x, int z) {
        return (y == 1 && x == 11 && z <= LENGTH - 6 && z >= LENGTH - 10)
                || (y == 2 && x == 12 && z <= LENGTH - 7 && z >= LENGTH - 9)
                || (y == 3 && x == 13 && z <= LENGTH - 7 && z >= LENGTH - 8);
    }

    private static boolean throneStairsNorth(int y, int x, int z) {
        return (y == 1 && (x == 11 || x == 12 || x == 18 || x == 19) && z == LENGTH - 5)
                || (y == 2 && (x == 12 || x == 18) && z == LENGTH - 6);
    }

    private static boolean lavaCatcherWest(int y, int x, int z) {
        return z == 2 && y == 4 && (x == 7 || x == WIDTH - 3);
    }

    private static boolean lavaCatcherEast(int y, int x, int z) {
        return z == 2 && y == 4 && (x == 3 || x == WIDTH - 7);
    }

    private static boolean lavaCatcherLeft(int y, int x, int z) {
        return (z == 1 && y == 3 && x <= WIDTH - 4 && x >= WIDTH - 6)
                || (z == 1 && y == 4 && (x == WIDTH - 3 || x == WIDTH - 7))
                || (z == 2 && y == 4 && x <= WIDTH - 4 && x >= WIDTH - 6);
    }

    private static boolean lavaCatcherRight(int y, int x, int z) {
        return (z == 1 && y == 3 && x >= 4 && x <= 6)
                || (z == 1 && y == 4 && (x == 3 || x == 7))
                || (z == 2 && y == 4 && x >= 4 && x <= 6);
    }

    private static boolean entranceLava(int y, int x, int z) {
        return z == 0 && y == HEIGHT - 3 && (x == 5 || x == WIDTH - 5);
    }

    private static boolean throneLava(int y, int x, int z) {
        return z == LENGTH && y == HEIGHT - 3 && (x == 4 || x == 9 || x == WIDTH - 4 || x == WIDTH - 9);
    }

    private static boolean throneDitch(int y, int x, int z) {
        return y == 0 && z == LENGTH - 1 && x != 0 && x != WIDTH && (x < 13 || x > 17);
    }

    private static boolean aisleTorch(int z) {
        return z == 9 || z == 11 || z == 16 || z == 21 || z == 23 || z == 28 || z == 33 || z == 35
                || z == 40 || z == 45 || z == 47 || z == 52 || z == 57 || z == 59 || z == 64 || z == 69 || z == 71;
    }

    private static boolean throneBack(int y, int x, int z) {
        return y >= 6 && y <= 10 && x > 13 && x < 17 && z == LENGTH - 1;
    }

    private static boolean entrancePlatformTorch(int y, int x, int z) {
        return (y == 2 && z == 5 && (x == 10 || x == WIDTH - 10))
                || (y == 3 && z == 3 && (x == 12 || x == WIDTH - 12));
    }

    private static boolean entranceCarpet(int y, int x, int z) {
        return (y == 2 && x > 13 && x < 17 && z == 5)
                || (y == 3 && z == 3 && x > 13 && x < 17)
                || (y == 4 && z == 1 && x > 13 && x < 17);
    }

    private static boolean throneCarpet(int y, int x, int z) {
        return (y == 6 && x > 13 && x < 17 && (z == LENGTH - 3 || z == LENGTH - 2))
                || (y == 4 && x > 13 && x < 17 && (z == LENGTH - 6 || z == LENGTH - 7));
    }

    private static boolean throneTorch(int y, int x, int z) {
        return (y == 5 && (x == 13 || x == 17) && z == LENGTH - 5)
                || (y == 8 && (x == 13 || x == 17) && z == LENGTH - 1);
    }

    private static boolean throneArms(int y, int x, int z) {
        return (y == 3 && (x == 13 || x == 17) && z == LENGTH - 6)
                || (y == 4 && (x == 13 || x == 17) && z == LENGTH - 5)
                || (y == 5 && (x == 13 || x == 17) && z == LENGTH - 4)
                || (y == 6 && (x == 13 || x == 17) && (z == LENGTH - 3 || z == LENGTH - 2))
                || (y == 7 && (x == 13 || x == 17) && z == LENGTH - 1);
    }

    private static boolean thronePlatform(int y, int x, int z) {
        return (y == 1 && x >= 13 && x <= 17 && z >= LENGTH - 9)
                || (y == 1 && (x == 12 || x == 18) && z >= LENGTH - 9 && z <= LENGTH - 6)
                || (y == 2 && x >= 13 && x <= 17 && z >= LENGTH - 8)
                || (y == 3 && x >= 13 && x <= 17 && z >= LENGTH - 5)
                || (y == 3 && x >= 14 && x <= 16 && z >= LENGTH - 7)
                || (y == 4 && x >= 13 && x <= 17 && z >= LENGTH - 4)
                || (y == 5 && x >= 13 && x <= 17 && z >= LENGTH - 3)
                || (y == 6 && (x == 13 || x == 17) && z == LENGTH - 1);
    }

    private static boolean entranceStairsNorth(int y, int x, int z) {
        return (y == 1 && z == 6 && x >= 10 && x <= WIDTH - 10)
                || (y == 2 && z == 4 && x >= 12 && x <= WIDTH - 12)
                || (y == 3 && z == 2 && x >= 14 && x <= WIDTH - 14);
    }

    private static boolean entranceStairsWest(int y, int x, int z) {
        return (y == 1 && x == WIDTH - 9 && z > 0 && z <= 6)
                || (y == 2 && x == WIDTH - 11 && z > 0 && z <= 4)
                || (y == 3 && x == WIDTH - 13 && z > 0 && z <= 2);
    }

    private static boolean entranceStairsEast(int y, int x, int z) {
        return (y == 1 && x == 9 && z > 0 && z <= 6)
                || (y == 2 && x == 11 && z > 0 && z <= 4)
                || (y == 3 && x == 13 && z > 0 && z <= 2);
    }

    private static boolean entrancePlatform(int y, int x, int z) {
        return (y == 1 && x >= 10 && x <= WIDTH - 10 && z <= 5)
                || (y == 2 && x >= 12 && x <= WIDTH - 12 && z <= 3)
                || (y == 3 && x >= 14 && x <= WIDTH - 14 && z == 1);
    }
}
