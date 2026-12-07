package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.civilization.PlayerCiv;

public class SentryEntity extends GuardEntity {
    public SentryEntity(EntityType<? extends SentryEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(28, 6, 0.28);
    }

    @Override
    protected boolean isFoe(Player player) {
        if (getCivilization() == null || ModEffects.royal(player)) {
            return false;
        }
        return PlayerCiv.get(player).map(data -> data.reputation(getCivilization()) <= -10).orElse(false);
    }
}
