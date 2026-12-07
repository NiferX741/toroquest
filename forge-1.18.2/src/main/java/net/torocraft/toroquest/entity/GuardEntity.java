package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class GuardEntity extends CivNpc {
    public GuardEntity(EntityType<? extends GuardEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(32, 5, 0.30);
    }

    @Override
    protected void registerGoals() {
        addGuardGoals(true);
    }
}
