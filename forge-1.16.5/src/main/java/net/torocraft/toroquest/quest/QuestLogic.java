package net.torocraft.toroquest.quest;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.registries.ForgeRegistries;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.QuestIds;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.entity.BasEntity;
import net.torocraft.toroquest.entity.CivMember;
import net.torocraft.toroquest.entity.CivNpc;
import net.torocraft.toroquest.entity.FugitiveEntity;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.entity.MageEntity;
import net.torocraft.toroquest.entity.MonolithEyeEntity;
import net.torocraft.toroquest.entity.RainbowKingEntity;
import net.torocraft.toroquest.entity.ToroEntity;
import net.torocraft.toroquest.world.WorldGen;

import java.util.Random;

public final class QuestLogic {
    private QuestLogic() {}

    public static void prepareTalk(ServerPlayerEntity player, LordEntity lord) {
        PlayerCiv.get(player).ifPresent(civ -> {
            Province province = provinceOf(player);
            if (province == null) {
                return;
            }
            if (civ.quest == null && civ.offer == null) {
                civ.offer = roll((ServerWorld) player.level, province, player.getRandom());
            }
            PlayerCiv.sync(player);
        });
    }

    public static boolean accept(ServerPlayerEntity player) {
        return PlayerCiv.get(player).map(civ -> {
            if (civ.quest != null || civ.offer == null) return false;
            Province here = provinceOf(player);
            if (here == null) return false;
            civ.quest = civ.offer.copy();
            civ.offer = null;
            onAccept(player, civ.quest, here);
            civ.adjust(here.civilization, 1);
            PlayerCiv.sync(player);
            player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.accepted"), false);
            return true;
        }).orElse(false);
    }

    public static boolean abandon(ServerPlayerEntity player) {
        return PlayerCiv.get(player).map(civ -> {
            if (civ.quest == null) return false;
            Province here = provinceOf(player);
            civ.quest = null;
            if (here != null) civ.adjust(here.civilization, -5);
            PlayerCiv.sync(player);
            player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.abandoned"), false);
            return true;
        }).orElse(false);
    }

    public static boolean complete(ServerPlayerEntity player) {
        return PlayerCiv.get(player).map(civ -> {
            CompoundNBT quest = civ.quest;
            Province here = provinceOf(player);
            if (quest == null || here == null) return false;
            if (!ready(player, quest, here)) {
                player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.not_ready"), false);
                return false;
            }
            int type = quest.getInt("type");
            if (type == QuestIds.GATHER || type == QuestIds.EXPLORE) {
                Item item = item(quest.getString("item"));
                int need = quest.getInt("count");
                removeItems(player, item, need);
            }
            int rep = quest.getInt("rep");
            if (player.hasEffect(net.torocraft.toroquest.ModEffects.LOYALTY.get())) {
                rep += Math.max(1, rep / 2);
            }
            civ.adjust(here.civilization, rep);
            reward(player, type);
            civ.quest = null;
            Advancements.grant(player, "first_quest");
            if (type == QuestIds.BOUNTY) Advancements.grant(player, "bounty_hunter");
            int total = civ.reputation(here.civilization);
            if (total >= 10) Advancements.grant(player, "friend");
            if (total >= 100) Advancements.grant(player, "ally");
            if (total >= 1000) Advancements.grant(player, "hero");
            PlayerCiv.sync(player);
            player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.complete", rep), false);
            return true;
        }).orElse(false);
    }

    public static void donate(ServerPlayerEntity player, IInventory container) {
        PlayerCiv.get(player).ifPresent(civ -> {
            Province here = provinceOf(player);
            if (here == null) return;
            int rep = 0;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty()) continue;
                if (stack.getItem() == Items.EMERALD) rep += 2 * stack.getCount();
                else if (stack.getItem() == Items.DIAMOND) rep += 8 * stack.getCount();
                else if (stack.getItem() == ModItems.TORO_LEATHER.get()) rep += 4 * stack.getCount();
                else rep += Math.max(1, stack.getCount() / 8);
                container.setItem(i, ItemStack.EMPTY);
            }
            if (rep > 0) {
                civ.adjust(here.civilization, rep);
                player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.donate", rep), true);
                PlayerCiv.sync(player);
            }
        });
    }

    public static void onKill(ServerPlayerEntity player, net.minecraft.entity.LivingEntity victim) {
        PlayerCiv.get(player).ifPresent(civ -> {
            Province here = provinceOf(player);
            if (here != null && here.civilization != null) {
                int delta = repForKill(victim, here);
                if (delta != 0) civ.adjust(here.civilization, delta);
            }
            CompoundNBT quest = civ.quest;
            if (quest != null) {
                int type = quest.getInt("type");
                if (type == QuestIds.KILL_MOBS && victim instanceof net.minecraft.entity.monster.MonsterEntity && here != null && here.cellX == quest.getInt("cellX") && here.cellZ == quest.getInt("cellZ")) {
                    bump(quest);
                } else if (type == QuestIds.KILL_ENEMY && victim instanceof CivNpc && ((CivNpc) victim).getCivilization() != null && ((CivNpc) victim).getCivilization() != here.civilization) {
                    bump(quest);
                } else if (type == QuestIds.KILL_BOSS && victim.getType().toString().contains(quest.getString("item"))) {
                    bump(quest);
                } else if (type == QuestIds.ENCAMPMENT && victim instanceof CivNpc && ((CivNpc) victim).isEncampment()) {
                    bump(quest);
                } else if (type == QuestIds.BOUNTY && victim instanceof FugitiveEntity) {
                    bump(quest);
                }
            }
            if (victim instanceof BasEntity) Advancements.grant(player, "bastion");
            if (victim instanceof MageEntity) Advancements.grant(player, "mage");
            if (victim instanceof RainbowKingEntity) Advancements.grant(player, "village_lord");
            PlayerCiv.sync(player);
        });
    }

    public static void onPlant(ServerPlayerEntity player, Block block) {
        if (!(block instanceof net.minecraft.block.CropsBlock) && block != Blocks.PUMPKIN_STEM && block != Blocks.MELON_STEM) return;
        PlayerCiv.get(player).ifPresent(civ -> {
            Province here = provinceOf(player);
            if (here == null) return;
            if (net.torocraft.toroquest.Config.cropsAffectRep() && player.getRandom().nextInt(5) == 0) {
                civ.adjust(here.civilization, 1);
            }
            CompoundNBT quest = civ.quest;
            if (quest != null && quest.getInt("type") == QuestIds.FARM && here.cellX == quest.getInt("cellX") && here.cellZ == quest.getInt("cellZ")) {
                bump(quest);
            }
            PlayerCiv.sync(player);
        });
    }

    public static void onBreak(ServerPlayerEntity player, BlockPos pos, Block block) {
        PlayerCiv.get(player).ifPresent(civ -> {
            Province here = provinceOf(player);
            CompoundNBT quest = civ.quest;
            if (quest == null || here == null) return;
            int type = quest.getInt("type");
            if (type == QuestIds.MINE && pos.getY() < 48 && ForgeRegistries.BLOCKS.getKey(block) != null
                    && ForgeRegistries.BLOCKS.getKey(block).toString().equals(quest.getString("item"))) {
                bump(quest);
                PlayerCiv.sync(player);
            }
            if (type == QuestIds.FARM && block instanceof net.minecraft.block.CropsBlock && net.torocraft.toroquest.Config.cropsAffectRep()) {
                civ.adjust(here.civilization, -1);
                PlayerCiv.sync(player);
            }
        });
    }

    public static void noteCourier(ServerPlayerEntity player) {
        PlayerCiv.get(player).ifPresent(civ -> {
            CompoundNBT quest = civ.quest;
            Province here = provinceOf(player);
            if (quest == null || here == null || quest.getInt("type") != QuestIds.COURIER || quest.getBoolean("flag")) return;
            if (here.cellX == quest.getInt("targetX") && here.cellZ == quest.getInt("targetZ")) {
                quest.putBoolean("flag", true);
                quest.putInt("prog", 1);
                player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.reply"), false);
                PlayerCiv.sync(player);
            }
        });
    }

    public static void noteExplore(ServerPlayerEntity player) {
        PlayerCiv.get(player).ifPresent(civ -> {
            CompoundNBT quest = civ.quest;
            if (quest == null || quest.getInt("type") != QuestIds.EXPLORE || quest.getBoolean("flag")) return;
            String token = quest.getString("biome");
            if (token.isEmpty()) return;
            net.minecraft.util.ResourceLocation key = ForgeRegistries.BIOMES.getKey(player.level.getBiome(player.blockPosition()));
            String path = key == null ? "" : key.getPath();
            if (!path.contains(token)) return;
            quest.putBoolean("flag", true);
            quest.putInt("prog", quest.getInt("count"));
            player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.quest.explored", quest.getString("hint")), false);
            PlayerCiv.sync(player);
        });
    }

    public static CompoundNBT view(ServerPlayerEntity player, PlayerCiv civ) {
        CompoundNBT tag = new CompoundNBT();
        Province here = provinceOf(player);
        tag.putBoolean("inside", here != null && civ.inside);
        if (here != null) {
            tag.putString("province", here.name);
            tag.putInt("civ", here.civilization.ordinal());
            tag.putInt("rep", civ.reputation(here.civilization));
        }
        writeQuest(tag, "offer", civ.offer);
        writeQuest(tag, "quest", civ.quest);
        tag.putBoolean("hasOffer", civ.offer != null);
        tag.putBoolean("hasQuest", civ.quest != null);
        return tag;
    }

    private static void writeQuest(CompoundNBT tag, String prefix, CompoundNBT quest) {
        if (quest == null) return;
        String cap = prefix.equals("offer") ? "offer" : "quest";
        tag.putInt(cap + "Type", quest.getInt("type"));
        tag.putInt(cap + "Count", quest.getInt("count"));
        tag.putInt(cap + (prefix.equals("offer") ? "Count" : "Need"), quest.getInt("count"));
        if (prefix.equals("quest")) {
            tag.putInt("questProg", quest.getInt("prog"));
            tag.putInt("questNeed", quest.getInt("count"));
            tag.putInt("questRep", quest.getInt("rep"));
            tag.putString("questItem", quest.getString("item"));
            tag.putString("questHint", quest.getString("hint"));
            tag.putBoolean("questFlag", quest.getBoolean("flag"));
        } else {
            tag.putInt("offerCount", quest.getInt("count"));
            tag.putInt("offerRep", quest.getInt("rep"));
            tag.putString("offerItem", quest.getString("item"));
            tag.putString("offerHint", quest.getString("hint"));
            tag.putInt("offerType", quest.getInt("type"));
        }
    }

    private static CompoundNBT roll(ServerWorld level, Province province, java.util.Random random) {
        int[] types = {QuestIds.GATHER, QuestIds.MINE, QuestIds.FARM, QuestIds.KILL_MOBS, QuestIds.KILL_ENEMY, QuestIds.KILL_BOSS, QuestIds.ENCAMPMENT, QuestIds.COURIER, QuestIds.BOUNTY, QuestIds.EXPLORE};
        int type = types[random.nextInt(types.length)];
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("type", type);
        tag.putInt("cellX", province.cellX);
        tag.putInt("cellZ", province.cellZ);
        tag.putInt("prog", 0);
        tag.putBoolean("flag", false);
        switch (type) {
            case QuestIds.GATHER: {
                Item[] pool = {Items.WHEAT, Items.LEATHER, Items.IRON_INGOT, Items.COAL, Items.EMERALD, Items.BONE};
                Item item = pool[random.nextInt(pool.length)];
                int count = 8 + random.nextInt(17);
                tag.putInt("count", count);
                tag.putInt("rep", 12 + count / 4);
                tag.putString("item", ForgeRegistries.ITEMS.getKey(item).toString());
                tag.putString("hint", "");
            }
                break;
            case QuestIds.MINE: {
                Block[] blocks = {Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE};
                Block block = blocks[random.nextInt(blocks.length)];
                tag.putInt("count", 16 + random.nextInt(17));
                tag.putInt("rep", 18);
                tag.putString("item", ForgeRegistries.BLOCKS.getKey(block).toString());
                tag.putString("hint", "y < 48");
            }
                break;
            case QuestIds.FARM: {
                tag.putInt("count", 12 + random.nextInt(13));
                tag.putInt("rep", 14);
                tag.putString("item", "minecraft:wheat");
                tag.putString("hint", province.name);
            }
                break;
            case QuestIds.KILL_MOBS: {
                tag.putInt("count", 8 + random.nextInt(9));
                tag.putInt("rep", 16);
                tag.putString("item", "hostile");
                tag.putString("hint", province.name);
            }
                break;
            case QuestIds.KILL_ENEMY: {
                CivilizationType enemy = other(province.civilization, random);
                tag.putInt("count", 4 + random.nextInt(3));
                tag.putInt("rep", 22);
                tag.putString("item", enemy.name());
                tag.putString("hint", enemy.langKey());
            }
                break;
            case QuestIds.KILL_BOSS: {
                String[] bosses = {"toro", "mage", "bas", "monolith_eye", "rainbow_king"};
                String boss = bosses[random.nextInt(bosses.length)];
                tag.putInt("count", 1);
                tag.putInt("rep", 40);
                tag.putString("item", boss);
                tag.putString("hint", boss);
            }
                break;
            case QuestIds.ENCAMPMENT: {
                tag.putInt("count", 5);
                tag.putInt("rep", 28);
                CivilizationType enemy = other(province.civilization, random);
                tag.putString("item", enemy.name());
                int dx = 60 + random.nextInt(40);
                int dz = 60 + random.nextInt(40);
                if (random.nextBoolean()) dx = -dx;
                if (random.nextBoolean()) dz = -dz;
                tag.putInt("px", province.center().getX() + dx);
                tag.putInt("pz", province.center().getZ() + dz);
                tag.putString("hint", (province.center().getX() + dx) + ", " + (province.center().getZ() + dz));
            }
                break;
            case QuestIds.COURIER: {
                int dx = random.nextInt(3) + 2;
                int dz = random.nextInt(3) + 2;
                if (random.nextBoolean()) dx = -dx;
                if (random.nextBoolean()) dz = -dz;
                Province target = province.offsetCells(level, dx, dz);
                tag.putInt("count", 1);
                tag.putInt("rep", 20);
                tag.putInt("targetX", target.cellX);
                tag.putInt("targetZ", target.cellZ);
                tag.putString("item", target.name);
                tag.putString("hint", target.name + " (" + target.center().getX() + ", " + target.center().getZ() + ")");
            }
                break;
            case QuestIds.EXPLORE: {
                String[] biomes = {"desert", "jungle", "swamp", "taiga", "savanna", "snow", "ocean", "badlands", "dark_forest"};
                Item[] artifacts = {Items.CACTUS, Items.COCOA_BEANS, Items.LILY_PAD, Items.SWEET_BERRIES, Items.ACACIA_SAPLING, Items.SNOWBALL, Items.PRISMARINE_SHARD, Items.GOLD_NUGGET, Items.RED_MUSHROOM};
                int[] counts = {8, 8, 4, 12, 4, 16, 4, 8, 8};
                int pick = random.nextInt(biomes.length);
                tag.putInt("count", counts[pick]);
                tag.putInt("rep", 20);
                tag.putString("item", ForgeRegistries.ITEMS.getKey(artifacts[pick]).toString());
                tag.putString("biome", biomes[pick]);
                tag.putString("hint", biomes[pick].replace('_', ' '));
            }
                break;
            default: {
                tag.putInt("count", 1);
                tag.putInt("rep", 24);
                tag.putString("item", "fugitive");
                tag.putString("hint", province.name);
            }
        }
        return tag;
    }

    private static void onAccept(ServerPlayerEntity player, CompoundNBT quest, Province here) {
        ServerWorld level = (ServerWorld) player.level;
        int type = quest.getInt("type");
        if (type == QuestIds.MINE) {
            ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
            pick.setHoverName(new net.minecraft.util.text.TranslationTextComponent("item.toroquest.provincial_pickaxe"));
            if (!player.inventory.add(pick)) player.drop(pick, false);
        } else if (type == QuestIds.ENCAMPMENT) {
            BlockPos pos = new BlockPos(quest.getInt("px"), level.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, quest.getInt("px"), quest.getInt("pz")), quest.getInt("pz"));
            CivilizationType enemy = CivilizationType.valueOf(quest.getString("item"));
            WorldGen.camp(level, pos, enemy);
        } else if (type == QuestIds.KILL_BOSS) {
            spawnBoss(level, player.blockPosition().offset(8 + player.getRandom().nextInt(6), 0, 8), quest.getString("item"));
        } else if (type == QuestIds.KILL_ENEMY) {
            CivilizationType enemy = CivilizationType.valueOf(quest.getString("item"));
            for (int i = 0; i < quest.getInt("count"); i++) {
                GuardEntity guard = WorldGen.spawn(level, ModEntities.GUARD.get(), player.blockPosition().offset(6 + i, 0, 4), enemy);
                if (guard != null) guard.equipGuard();
            }
        } else if (type == QuestIds.BOUNTY) {
            FugitiveEntity fugitive = WorldGen.spawn(level, ModEntities.FUGITIVE.get(), player.blockPosition().offset(10, 0, -6), here.civilization);
            if (fugitive != null) {
                fugitive.setCustomName(new net.minecraft.util.text.TranslationTextComponent("entity.toroquest.fugitive"));
            }
        }
    }

    private static void spawnBoss(ServerWorld level, BlockPos around, String id) {
        BlockPos pos = level.getHeightmapPos(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, around);
        MobEntity mob;
        if ("mage".equals(id)) mob = WorldGen.spawn(level, ModEntities.MAGE.get(), pos, null);
        else if ("bas".equals(id)) mob = WorldGen.spawn(level, ModEntities.BAS.get(), pos, null);
        else if ("monolith_eye".equals(id)) mob = WorldGen.spawn(level, ModEntities.MONOLITH_EYE.get(), pos.above(4), null);
        else if ("rainbow_king".equals(id)) mob = WorldGen.spawn(level, ModEntities.RAINBOW_KING.get(), pos, null);
        else mob = WorldGen.spawn(level, ModEntities.TORO.get(), pos, null);
        if (mob != null) {
            mob.setPersistenceRequired();
        }
    }

    private static boolean ready(ServerPlayerEntity player, CompoundNBT quest, Province here) {
        int type = quest.getInt("type");
        if (type == QuestIds.GATHER) {
            return count(player, item(quest.getString("item"))) >= quest.getInt("count");
        }
        if (type == QuestIds.COURIER) {
            return quest.getBoolean("flag") && here.cellX == quest.getInt("cellX") && here.cellZ == quest.getInt("cellZ");
        }
        if (type == QuestIds.EXPLORE) {
            return quest.getBoolean("flag")
                    && here.cellX == quest.getInt("cellX") && here.cellZ == quest.getInt("cellZ")
                    && count(player, item(quest.getString("item"))) >= quest.getInt("count");
        }
        if (type == QuestIds.KILL_BOSS) {
            if (quest.getInt("prog") >= 1) return true;
            return bossNearbyDeadCheck(player, quest.getString("item"));
        }
        return quest.getInt("prog") >= quest.getInt("count");
    }

    private static boolean bossNearbyDeadCheck(ServerPlayerEntity player, String id) {
        AxisAlignedBB box = player.getBoundingBox().inflate(48);
        Class<?> type = ToroEntity.class;
        if ("mage".equals(id)) type = MageEntity.class;
        else if ("bas".equals(id)) type = BasEntity.class;
        else if ("monolith_eye".equals(id)) type = MonolithEyeEntity.class;
        else if ("rainbow_king".equals(id)) type = RainbowKingEntity.class;
        final Class<?> kind = type;
        return ((ServerWorld) player.level).getEntitiesOfClass(MobEntity.class, box, mob -> kind.isInstance(mob) && !mob.isAlive()).isEmpty()
                && ((ServerWorld) player.level).getEntitiesOfClass(MobEntity.class, box, kind::isInstance).isEmpty()
                && false;
    }

    private static void reward(ServerPlayerEntity player, int type) {
        ItemStack stack = new ItemStack(Items.EMERALD, 4);
        if (type == QuestIds.KILL_BOSS) stack = new ItemStack(Items.DIAMOND, 3);
        else if (type == QuestIds.ENCAMPMENT || type == QuestIds.BOUNTY) stack = new ItemStack(Items.EMERALD, 8);
        else if (type == QuestIds.COURIER) stack = new ItemStack(Items.EMERALD, 6);
        else if (type == QuestIds.EXPLORE) stack = new ItemStack(Items.EMERALD, 5);
        if (!player.inventory.add(stack)) {
            player.drop(stack, false);
        }
        player.giveExperiencePoints(25 + type * 5);
    }

    private static int repForKill(net.minecraft.entity.LivingEntity victim, Province province) {
        if (victim instanceof FugitiveEntity) return 5;
        if (victim instanceof net.minecraft.entity.merchant.villager.VillagerEntity) return -10;
        if (victim instanceof CivNpc) { CivNpc npc = (CivNpc) victim;
            int amount = npc.getCivilization() == null ? -1 : npc.getCivilization() == province.civilization ? -10 : 10;
            if (npc instanceof LordEntity) amount *= 10;
            return amount;
        }
        if (victim instanceof net.minecraft.entity.monster.MonsterEntity) return 1;
        if (net.torocraft.toroquest.Config.animalsAffectRep() && victim instanceof net.minecraft.entity.passive.AnimalEntity) return -1;
        return 0;
    }

    private static void bump(CompoundNBT quest) {
        quest.putInt("prog", quest.getInt("prog") + 1);
    }

    private static CivilizationType other(CivilizationType civ, java.util.Random random) {
        CivilizationType enemy = CivilizationType.values()[random.nextInt(CivilizationType.values().length)];
        if (enemy == civ) enemy = CivilizationType.values()[(enemy.ordinal() + 1) % CivilizationType.values().length];
        return enemy;
    }

    private static Item item(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(id));
        return item == null ? Items.WHEAT : item;
    }

    private static int count(PlayerEntity player, Item item) {
        int n = 0;
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == item) n += stack.getCount();
        }
        return n;
    }

    private static void removeItems(PlayerEntity player, Item item, int count) {
        int left = count;
        for (int i = 0; i < player.inventory.getContainerSize() && left > 0; i++) {
            ItemStack stack = player.inventory.getItem(i);
            if (stack.getItem() == item) {
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                left -= take;
            }
        }
    }

    public static Province provinceOf(ServerPlayerEntity player) {
        return Province.at((ServerWorld) player.level, player.blockPosition());
    }

    public static void dropAt(ServerWorld level, BlockPos pos, ItemStack stack) {
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack));
    }

    @SuppressWarnings("unused")
    private static EntityType<?> ignore(Random random) {
        return ModEntities.GUARD.get();
    }
}
