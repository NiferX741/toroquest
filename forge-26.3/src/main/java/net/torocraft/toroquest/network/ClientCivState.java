package net.torocraft.toroquest.network;

import net.minecraft.nbt.CompoundTag;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;

/** Client-side mirror of the local player's civilization state. Safe to load on a dedicated server. */
public final class ClientCivState {
    public static boolean inside;
    public static String province = "";
    public static int civId = -1;
    public static int rep;
    public static boolean hasOffer;
    public static int offerType;
    public static int offerCount;
    public static int offerRep;
    public static String offerItem = "";
    public static String offerHint = "";
    public static boolean hasQuest;
    public static int questType;
    public static int questProg;
    public static int questNeed;
    public static int questRep;
    public static String questItem = "";
    public static String questHint = "";
    public static boolean questFlag;

    private ClientCivState() {}

    public static void read(CompoundTag tag) {
        inside = tag.getBooleanOr("inside", false);
        province = tag.getStringOr("province", "");
        civId = tag.getIntOr("civ", 0);
        rep = tag.getIntOr("rep", 0);
        hasOffer = tag.getBooleanOr("hasOffer", false);
        offerType = tag.getIntOr("offerType", 0);
        offerCount = tag.getIntOr("offerCount", 0);
        offerRep = tag.getIntOr("offerRep", 0);
        offerItem = tag.getStringOr("offerItem", "");
        offerHint = tag.getStringOr("offerHint", "");
        hasQuest = tag.getBooleanOr("hasQuest", false);
        questType = tag.getIntOr("questType", 0);
        questProg = tag.getIntOr("questProg", 0);
        questNeed = tag.getIntOr("questNeed", 0);
        questRep = tag.getIntOr("questRep", 0);
        questItem = tag.getStringOr("questItem", "");
        questHint = tag.getStringOr("questHint", "");
        questFlag = tag.getBooleanOr("questFlag", false);
    }

    public static CivilizationType civ() {
        return CivilizationType.byId(civId);
    }

    public static ReputationLevel level() {
        CivilizationType civ = civ();
        return civ == null ? ReputationLevel.DRIFTER : ReputationLevel.fromReputation(rep);
    }
}
