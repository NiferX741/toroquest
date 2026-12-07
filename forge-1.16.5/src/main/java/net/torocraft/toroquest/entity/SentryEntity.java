package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.civilization.PlayerCiv;

public class SentryEntity extends GuardEntity {
    public SentryEntity(EntityType<? extends SentryEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(28, 6, 0.28);
    }

    @Override
    protected boolean isFoe(PlayerEntity player) {
        if (getCivilization() == null || ModEffects.royal(player)) {
            return false;
        }
        return PlayerCiv.get(player).map(data -> data.reputation(getCivilization()) <= -10).orElse(false);
    }
}
