package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.world.World;

public class GuardEntity extends CivNpc {
    public GuardEntity(EntityType<? extends GuardEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(32, 5, 0.30);
    }

    @Override
    protected void registerGoals() {
        addGuardGoals(true);
    }
}
