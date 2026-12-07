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
        inside = tag.getBoolean("inside");
        province = tag.getString("province");
        civId = tag.getInt("civ");
        rep = tag.getInt("rep");
        hasOffer = tag.getBoolean("hasOffer");
        offerType = tag.getInt("offerType");
        offerCount = tag.getInt("offerCount");
        offerRep = tag.getInt("offerRep");
        offerItem = tag.getString("offerItem");
        offerHint = tag.getString("offerHint");
        hasQuest = tag.getBoolean("hasQuest");
        questType = tag.getInt("questType");
        questProg = tag.getInt("questProg");
        questNeed = tag.getInt("questNeed");
        questRep = tag.getInt("questRep");
        questItem = tag.getString("questItem");
        questHint = tag.getString("questHint");
        questFlag = tag.getBoolean("questFlag");
    }

    public static CivilizationType civ() {
        return CivilizationType.byId(civId);
    }

    public static ReputationLevel level() {
        CivilizationType civ = civ();
        return civ == null ? ReputationLevel.DRIFTER : ReputationLevel.fromReputation(rep);
    }
}
