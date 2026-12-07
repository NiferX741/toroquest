package net.torocraft.toroquest.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.torocraft.toroquest.entity.TorchArrow;

public class TorchArrowItem extends ArrowItem {
    public TorchArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrowEntity createArrow(World level, ItemStack stack, LivingEntity shooter) {
        return new TorchArrow(level, shooter);
    }
}
