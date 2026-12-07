package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.BlockState;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModItems;

public class TorchArrow extends ArrowEntity {
    public TorchArrow(EntityType<? extends TorchArrow> type, World level) {
        super(type, level);
    }

    public TorchArrow(World level, LivingEntity shooter) {
        super(ModEntities.TORCH_ARROW.get(), level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        setRemainingFireTicks(200);
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult hit) {
        super.onHitBlock(hit);
        if (level.isClientSide) return;
        Direction facing = hit.getDirection();
        BlockPos place = hit.getBlockPos().offset(facing.getStepX(), facing.getStepY(), facing.getStepZ());
        BlockState torch = hit.getDirection() == Direction.UP
                ? Blocks.TORCH.defaultBlockState()
                : Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, hit.getDirection());
        if (level.getBlockState(place).isAir() && torch.canSurvive(level, place)) {
            level.setBlock(place, torch, 3);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.TORCH_ARROW.get());
    }
}
