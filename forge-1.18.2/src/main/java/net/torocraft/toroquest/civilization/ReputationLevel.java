package net.torocraft.toroquest.civilization;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public enum ReputationLevel {
    HERO(0.7),
    ALLY(0.9),
    FRIEND(1.0),
    DRIFTER(1.7),
    OUTCAST(10.0),
    ENEMY(50.0),
    VILLAIN(100.0);

    private final double priceMultiplier;

    ReputationLevel(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double priceMultiplier() {
        return priceMultiplier;
    }

    public int adjustPrice(int price) {
        return Mth.clamp((int) (price * priceMultiplier), 1, 64);
    }

    public Component displayName() {
        return new net.minecraft.network.chat.TranslatableComponent("civilization.reputation_level." + name().toLowerCase());
    }

    public boolean canTrade() {
        return this == DRIFTER || this == FRIEND || this == ALLY || this == HERO;
    }

    public boolean isAllyOrBetter() {
        return this == ALLY || this == HERO;
    }

    public boolean isFriendOrBetter() {
        return this == FRIEND || isAllyOrBetter();
    }

    public static ReputationLevel fromReputation(int rep) {
        if (rep <= -1000) return VILLAIN;
        if (rep <= -100) return ENEMY;
        if (rep <= -10) return OUTCAST;
        if (rep < 10) return DRIFTER;
        if (rep < 100) return FRIEND;
        if (rep < 1000) return ALLY;
        return HERO;
    }
}
