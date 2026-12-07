package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class RainbowGuardEntity extends GuardEntity {
    public RainbowGuardEntity(EntityType<? extends RainbowGuardEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(40, 7, 0.32);
    }

    @Override
    protected boolean isFoe(PlayerEntity player) {
        return true;
    }
}
