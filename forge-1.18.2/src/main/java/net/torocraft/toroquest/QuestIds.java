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
        return switch (id) {
            case MINE -> "quests.mine";
            case KILL_MOBS -> "quests.kill_mobs";
            case KILL_ENEMY -> "quests.kill_enemy";
            case KILL_BOSS -> "quests.kill_boss";
            case FARM -> "quests.farm";
            case GATHER -> "quests.gather";
            case ENCAMPMENT -> "quests.enemey_encampment";
            case COURIER -> "quests.courier";
            case BOUNTY -> "quests.bounty_hunter";
            case EXPLORE -> "quests.explore";
            default -> "quests.gather";
        };
    }
}
