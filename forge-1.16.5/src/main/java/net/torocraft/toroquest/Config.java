package net.torocraft.toroquest;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue STRUCTURE_SPAWN = BUILDER
            .comment("One out of X chunks tries to place a special structure (monolith, mage tower, bastion, throne, graveyard).")
            .defineInRange("structureSpawnChance", 1500, 100, 100000);
    private static final ForgeConfigSpec.IntValue STRUCTURE_MIN = BUILDER
            .comment("Minimum chunk-distance squared between any two special structures.")
            .defineInRange("structureMinDistance", 500, 16, 100000);
    private static final ForgeConfigSpec.IntValue STRUCTURE_SAME = BUILDER
            .comment("Minimum chunk-distance squared between two special structures of the same type.")
            .defineInRange("structureMinDistanceBetweenSame", 4000, 16, 100000);
    private static final ForgeConfigSpec.IntValue PROVINCE_CHUNKS = BUILDER
            .comment("Width of a civilization province, in chunks. The keep generates as a village center. Shops, barracks and guard towers generate as village houses.")
            .defineInRange("provinceSizeChunks", 40, 16, 128);
    private static final ForgeConfigSpec.DoubleValue TORO_HEALTH = BUILDER
            .defineInRange("toroHealthMultiplier", 1.0, 0.01, 100.0);
    private static final ForgeConfigSpec.DoubleValue TORO_DAMAGE = BUILDER
            .defineInRange("toroAttackDamageMultiplier", 1.0, 0.01, 100.0);
    private static final ForgeConfigSpec.DoubleValue BOSS_HEALTH = BUILDER
            .defineInRange("bossHealthMultiplier", 1.0, 0.01, 100.0);
    private static final ForgeConfigSpec.DoubleValue BOSS_DAMAGE = BUILDER
            .defineInRange("bossAttackDamageMultiplier", 1.0, 0.01, 100.0);
    private static final ForgeConfigSpec.BooleanValue CROPS = BUILDER
            .comment("Gain reputation when planting crops and lose it when harvesting them.")
            .define("cropsAffectRep", true);
    private static final ForgeConfigSpec.BooleanValue ANIMALS = BUILDER
            .comment("Gain reputation when breeding animals and lose it when killing them.")
            .define("animalsAffectRep", true);
    private static final ForgeConfigSpec.BooleanValue NAMES = BUILDER
            .define("specificEntityNames", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {}

    public static int structureSpawnChance() { return STRUCTURE_SPAWN.get(); }
    public static int structureMinDistance() { return STRUCTURE_MIN.get(); }
    public static int structureMinDistanceBetweenSame() { return STRUCTURE_SAME.get(); }
    public static int provinceSizeChunks() { return PROVINCE_CHUNKS.get(); }
    public static float toroHealth() { return TORO_HEALTH.get().floatValue(); }
    public static float toroDamage() { return TORO_DAMAGE.get().floatValue(); }
    public static float bossHealth() { return BOSS_HEALTH.get().floatValue(); }
    public static float bossDamage() { return BOSS_DAMAGE.get().floatValue(); }
    public static boolean cropsAffectRep() { return CROPS.get(); }
    public static boolean animalsAffectRep() { return ANIMALS.get(); }
    public static boolean specificEntityNames() { return NAMES.get(); }
}
