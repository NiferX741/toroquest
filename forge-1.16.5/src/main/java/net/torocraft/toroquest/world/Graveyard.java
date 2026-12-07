package net.torocraft.toroquest.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.ModItems;

import javax.annotation.Nullable;

/** The original graveyard: rows of graves, buried chests, and a fence or cobble wall. */
public final class Graveyard {
    private Graveyard() {}

    @Nullable
    public static BlockPos generate(ServerWorld level, BlockPos pos) {
        BlockPos origin = surface(level, pos.getX(), pos.getZ());
        if (origin == null) return null;
        int rows = 1 + level.random.nextInt(3);
        int cols = 2 + level.random.nextInt(4);
        boolean granite = level.random.nextBoolean();
        BlockState top = granite ? Blocks.POLISHED_GRANITE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState wall = granite ? Blocks.COBBLESTONE_WALL.defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState();
        BlockState marker = granite ? Blocks.COBBLESTONE_WALL.defaultBlockState() : Blocks.OAK_SIGN.defaultBlockState();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                grave(level, origin.offset(col * 2, 0, row * 4), top, marker);
            }
        }
        for (int x = -2; x <= cols * 2; x++) {
            post(level, origin, x, -2, wall);
            post(level, origin, x, rows * 4 - 1, wall);
        }
        for (int z = -1; z <= rows * 4 - 2; z++) {
            post(level, origin, -2, z, wall);
            post(level, origin, cols * 2, z, wall);
        }
        return origin;
    }

    private static void grave(ServerWorld level, BlockPos at, BlockState top, BlockState marker) {
        BlockPos ground = surface(level, at.getX(), at.getZ());
        if (ground == null) return;
        level.setBlock(ground, top, 2);
        level.setBlock(ground.offset(0, 0, 1), top, 2);
        chest(level, ground.offset(0, -1, 0));
        chest(level, ground.offset(0, -1, 1));
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        fillDown(level, ground.offset(1, 0, -1), gravel);
        fillDown(level, ground.offset(1, 0, 0), gravel);
        fillDown(level, ground.offset(1, 0, 1), gravel);
        fillDown(level, ground.offset(1, 0, 2), gravel);
        fillDown(level, ground.offset(-1, 0, -1), gravel);
        fillDown(level, ground.offset(-1, 0, 0), gravel);
        fillDown(level, ground.offset(-1, 0, 1), gravel);
        fillDown(level, ground.offset(-1, 0, 2), gravel);
        fillDown(level, ground.offset(0, 0, -1), gravel);
        fillDown(level, ground.offset(0, 0, 2), gravel);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 2; z++) {
                level.setBlock(ground.offset(x, 1, z), Blocks.AIR.defaultBlockState(), 2);
            }
        }
        level.setBlock(ground.offset(0, 1, -1), marker, 2);
    }

    private static void post(ServerWorld level, BlockPos origin, int x, int z, BlockState wall) {
        BlockPos ground = surface(level, origin.getX() + x, origin.getZ() + z);
        if (ground == null) return;
        level.setBlock(ground.above(), wall, 2);
    }

    private static void chest(ServerWorld level, BlockPos pos) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
        if (!(level.getBlockEntity(pos) instanceof ChestTileEntity)) return;
        ChestTileEntity chest = (ChestTileEntity) level.getBlockEntity(pos);
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            int roll = level.random.nextInt(8);
            if (roll == 0) chest.setItem(slot, new ItemStack(Items.BONE, 1 + level.random.nextInt(5)));
            else if (roll == 1) chest.setItem(slot, new ItemStack(Items.ROTTEN_FLESH, 1 + level.random.nextInt(5)));
            else if (roll == 2 && level.random.nextInt(20) == 0) {
                ItemStack prize = new ItemStack(Items.DIAMOND);
                int pick = level.random.nextInt(4);
                if (pick == 1) prize = new ItemStack(Items.EMERALD);
                else if (pick == 2) prize = new ItemStack(Items.GOLD_INGOT);
                else if (pick == 3) prize = new ItemStack(ModItems.ROYAL_HELMET.get());
                chest.setItem(slot, prize);
            }
        }
    }

    private static void fillDown(ServerWorld level, BlockPos pos, BlockState fill) {
        BlockState under = null;
        for (int i = 0; i < 16 && pos.getY() > 1 && !isGround(under); i++) {
            level.setBlock(pos, fill, 2);
            pos = pos.below();
            under = level.getBlockState(pos);
        }
    }

    @Nullable
    private static BlockPos surface(ServerWorld level, int x, int z) {
        int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        while (y > 5) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.getFluidState().isEmpty()) return null;
            if (isGround(state)) return new BlockPos(x, y, z);
            y--;
        }
        return null;
    }

    private static boolean isGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) return false;
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) return false;
        if (state.getBlock() instanceof net.minecraft.block.BushBlock) return false;
        return state.getMaterial().isSolid();
    }
}
