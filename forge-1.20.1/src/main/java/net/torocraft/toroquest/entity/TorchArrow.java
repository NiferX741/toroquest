package net.torocraft.toroquest.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModItems;

public class TorchArrow extends Arrow {
    public TorchArrow(EntityType<? extends TorchArrow> type, Level level) {
        super(type, level);
    }

    public TorchArrow(Level level, LivingEntity shooter) {
        super(ModEntities.TORCH_ARROW.get(), level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        setRemainingFireTicks(200);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level().isClientSide()) return;
        BlockPos place = hit.getBlockPos().relative(hit.getDirection());
        BlockState torch = hit.getDirection() == Direction.UP
                ? Blocks.TORCH.defaultBlockState()
                : Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, hit.getDirection());
        if (level().getBlockState(place).isAir() && torch.canSurvive(level(), place)) {
            level().setBlock(place, torch, 3);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.TORCH_ARROW.get());
    }
}
