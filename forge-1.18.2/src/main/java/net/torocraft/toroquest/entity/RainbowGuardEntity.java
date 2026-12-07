package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class RainbowGuardEntity extends GuardEntity {
    public RainbowGuardEntity(EntityType<? extends RainbowGuardEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(40, 7, 0.32);
    }

    @Override
    protected boolean isFoe(Player player) {
        return true;
    }
}
