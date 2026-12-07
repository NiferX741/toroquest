package net.torocraft.toroquest.civilization;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.IFormattableTextComponent;

public enum CivilizationType {
    EARTH(0x5B8C3A),
    WIND(0xC5E8F5),
    FIRE(0xD35400),
    WATER(0x2471A3),
    MOON(0x6C3483),
    SUN(0xF4D03F);

    public final int color;

    CivilizationType(int color) {
        this.color = color;
    }

    public String langKey() {
        return "civilization." + name().toLowerCase() + ".name";
    }

    public IFormattableTextComponent displayName() {
        return new net.minecraft.util.text.TranslationTextComponent(langKey());
    }

    /** Column of this civilization's emblem on textures/gui/icons.png. The file is not in enum order. */
    public int badgeColumn() {
        switch (this) {
            case SUN: return 1;
            case WATER: return 2;
            case WIND: return 3;
            case MOON: return 4;
            case FIRE: return 5;
            default: return 0;
        }
    }

    public static CivilizationType byId(int id) {
        CivilizationType[] values = values();
        if (id < 0 || id >= values.length) {
            return null;
        }
        return values[id];
    }
}
