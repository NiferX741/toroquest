package net.torocraft.toroquest.entity;

import net.torocraft.toroquest.civilization.CivilizationType;

public interface CivMember {
    CivilizationType getCivilization();

    void setCivilization(CivilizationType type);
}
