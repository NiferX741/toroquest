package net.torocraft.toroquest;

/** Quest type ids, kept stable with the 1.12 registry. */
public final class QuestIds {
    public static final int MINE = 1;
    public static final int KILL_MOBS = 2;
    public static final int KILL_ENEMY = 3;
    public static final int KILL_BOSS = 4;
    public static final int FARM = 5;
    public static final int GATHER = 6;
    public static final int ENCAMPMENT = 7;
    public static final int COURIER = 8;
    public static final int BOUNTY = 9;
    public static final int EXPLORE = 10;

    private QuestIds() {}

    public static void init() {
        // Ids are constants; this method exists so setup has a single registration hook.
    }

    public static String lang(int id) {
        if (id == MINE) return "quests.mine";
        if (id == KILL_MOBS) return "quests.kill_mobs";
        if (id == KILL_ENEMY) return "quests.kill_enemy";
        if (id == KILL_BOSS) return "quests.kill_boss";
        if (id == FARM) return "quests.farm";
        if (id == GATHER) return "quests.gather";
        if (id == ENCAMPMENT) return "quests.enemey_encampment";
        if (id == COURIER) return "quests.courier";
        if (id == BOUNTY) return "quests.bounty_hunter";
        if (id == EXPLORE) return "quests.explore";
        return "quests.gather";
    }
}
