package net.torocraft.toroquest.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.entity.CivNpc;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.entity.ShopkeeperEntity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class WorldGen {
    private static final Map<String, BlockState> PALETTE = palette();

    private WorldGen() {}

    public static void village(ServerLevel level, BlockPos center, CivilizationType civ) {
        int guards = 0;
        int lords = 0;
        int shops = 0;
        guards = place(level, "keep", center, civ, Kind.KEEP, guards);
        shops = place(level, "shop", center.offset(18, 0, 0), civ, Kind.SHOP, shops);
        guards = place(level, "barracks", center.offset(-18, 0, 0), civ, Kind.GUARD, guards);
        place(level, "cabin", center.offset(0, 0, 18), civ, Kind.NONE, guards);
        guards = place(level, "guardTower", center.offset(0, 0, -16), civ, Kind.GUARD, guards);
        guards = place(level, "guardTower2", center.offset(16, 0, 16), civ, Kind.GUARD, guards);
        place(level, "trophy", center.offset(-16, 0, 16), civ, Kind.NONE, guards);
        if (lords == 0) {
            spawnLord(level, surface(level, center), civ);
        }
        ToroQuest.LOG.info("Placed {} village at {}", civ, center);
    }

    public static void camp(ServerLevel level, BlockPos pos, CivilizationType enemy) {
        BlockPos origin = surface(level, pos);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                level.setBlock(origin.offset(x, -1, z), Blocks.COARSE_DIRT.defaultBlockState(), 2);
                if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                    level.setBlock(origin.offset(x, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(origin, Blocks.CAMPFIRE.defaultBlockState(), 2);
        level.setBlock(origin.offset(1, 0, 1), Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState(), 2);
        level.setBlock(origin.offset(1, 1, 1), Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState(), 2);
        for (int i = 0; i < 5; i++) {
            GuardEntity guard = spawn(level, ModEntities.GUARD.get(), origin.offset(i - 2, 1, -1), enemy);
            if (guard != null) {
                guard.equipGuard();
                guard.setEncampment(true);
            }
        }
    }

    public static void special(ServerLevel level, BlockPos pos, String type) {
        switch (type) {
            case "monolith" -> monolith(level, pos);
            case "mage_tower" -> mageTower(level, pos);
            case "bastions_lair" -> bastion(level, pos);
            case "throne_room" -> throne(level, pos);
            case "graveyard" -> graveyard(level, pos);
            default -> {}
        }
        ToroQuest.LOG.info("Placed {} at {}", type, pos);
    }

    private static void monolith(ServerLevel level, BlockPos pos) {
        BlockPos ground = surface(level, pos);
        for (int y = 0; y < 14; y++) {
            BlockState state = y % 3 == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
            level.setBlock(ground.offset(0, y, 0), state, 2);
            if (y < 2) {
                level.setBlock(ground.offset(1, y, 0), Blocks.OBSIDIAN.defaultBlockState(), 2);
                level.setBlock(ground.offset(-1, y, 0), Blocks.OBSIDIAN.defaultBlockState(), 2);
                level.setBlock(ground.offset(0, y, 1), Blocks.OBSIDIAN.defaultBlockState(), 2);
                level.setBlock(ground.offset(0, y, -1), Blocks.OBSIDIAN.defaultBlockState(), 2);
            }
        }
        spawn(level, ModEntities.MONOLITH_EYE.get(), ground.above(15), null);
    }

    private static void mageTower(ServerLevel level, BlockPos pos) {
        BlockPos ground = surface(level, pos);
        for (int y = 0; y < 16; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2;
                    BlockPos at = ground.offset(x, y, z);
                    if (y == 0 || y == 5 || y == 10 || y == 15) {
                        level.setBlock(at, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    } else if (edge) {
                        level.setBlock(at, (x == 0 || z == 0) && y % 3 == 1 ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState(), 2);
                    } else if (x == 0 && z == 0) {
                        level.setBlock(at, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH), 2);
                    } else {
                        level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(ground.offset(0, 1, 2), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(ground.offset(0, 2, 2), Blocks.AIR.defaultBlockState(), 2);
        var mage = spawn(level, ModEntities.MAGE.get(), ground.above(11), null);
        if (mage != null) mage.setPersistenceRequired();
    }

    private static void bastion(ServerLevel level, BlockPos pos) {
        BlockPos ground = surface(level, pos);
        BlockPos floor = ground.below(5);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 0; y <= 5; y++) {
                    boolean shell = Math.abs(x) == 4 || Math.abs(z) == 4 || y == 0 || y == 5;
                    BlockState state = shell ? (y == 5 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.NETHER_BRICKS.defaultBlockState()) : Blocks.AIR.defaultBlockState();
                    level.setBlock(floor.offset(x, y, z), state, 2);
                }
            }
        }
        level.setBlock(floor.offset(2, 1, 2), Blocks.LAVA.defaultBlockState(), 2);
        var bas = spawn(level, ModEntities.BAS.get(), floor.above(1), null);
        if (bas != null) bas.setPersistenceRequired();
    }

    private static void throne(ServerLevel level, BlockPos pos) {
        ThroneRoom.generate(level, pos);
    }

    private static void graveyard(ServerLevel level, BlockPos pos) {
        BlockPos ground = surface(level, pos);
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                level.setBlock(ground.offset(x, -1, z), Blocks.PODZOL.defaultBlockState(), 2);
                level.setBlock(ground.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 2);
                if (Math.abs(x) == 6 || Math.abs(z) == 6) {
                    level.setBlock(ground.offset(x, 0, z), Blocks.DARK_OAK_FENCE.defaultBlockState(), 2);
                }
            }
        }
        for (int i = -2; i <= 2; i++) {
            level.setBlock(ground.offset(i * 2, 0, 0), Blocks.COBBLESTONE.defaultBlockState(), 2);
            level.setBlock(ground.offset(i * 2, 1, 0), Blocks.COBBLESTONE_WALL.defaultBlockState(), 2);
            level.setBlock(ground.offset(i * 2, 0, 3), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
        }
        level.setBlock(ground.offset(0, 1, -3), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        for (int i = 0; i < 3; i++) {
            spawn(level, ModEntities.VAMPIRE_BAT.get(), ground.offset(i - 1, 2, 1), null);
        }
    }

    private enum Kind { KEEP, SHOP, GUARD, NONE }

    private static int place(ServerLevel level, String name, BlockPos around, CivilizationType civ, Kind kind, int spawned) {
        BlockPos origin = surface(level, around);
        InputStream in = WorldGen.class.getClassLoader().getResourceAsStream("assets/toroquest/structures/" + name + ".txt");
        if (in == null) return spawned;
        int y = 0;
        int z = 0;
        int guards = spawned;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("####")) {
                    y++;
                    z = 0;
                    continue;
                }
                char[] chars = line.toCharArray();
                int x = 0;
                for (int i = 0; i < chars.length - 1; i += 2) {
                    String code = "" + chars[i] + chars[i + 1];
                    BlockPos at = origin.offset(x, y, z);
                    if (code.equals("xx") || code.equals("x1") || code.equals("xl")) {
                        level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                        guards = marker(level, at, civ, kind, code, guards);
                    } else if (!code.equals("  ")) {
                        put(level, at, code, y == 0);
                    }
                    x++;
                }
                z++;
            }
        } catch (Exception e) {
            ToroQuest.LOG.warn("Failed to place {}", name, e);
        }
        return guards;
    }

    private static int marker(ServerLevel level, BlockPos at, CivilizationType civ, Kind kind, String code, int guards) {
        if ("xl".equals(code)) {
            LordEntity lord = spawn(level, ModEntities.LORD.get(), at, civ);
            if (lord != null) lord.equipRoyal();
            return guards;
        }
        if (kind == Kind.SHOP) {
            spawn(level, ModEntities.SHOPKEEPER.get(), at, civ);
            return guards;
        }
        if ((kind == Kind.KEEP || kind == Kind.GUARD) && guards < 12) {
            GuardEntity guard = spawn(level, ModEntities.GUARD.get(), at, civ);
            if (guard != null) {
                guard.equipGuard();
                guard.setHome(at);
            }
            return guards + 1;
        }
        return guards;
    }

    private static void put(ServerLevel level, BlockPos at, String code, boolean foundation) {
        BlockState state = PALETTE.get(code);
        if (state == null) {
            state = extra(code);
        }
        if (state == null || state.isAir() && "--".equals(code)) {
            if ("--".equals(code)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
            return;
        }
        if (state.isAir()) {
            level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
            return;
        }
        level.setBlock(at, state, 2);
        if (state.getBlock() instanceof DoorBlock) {
            level.setBlock(at.above(), state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
        }
        if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.FOOT) {
            Direction facing = state.getValue(BedBlock.FACING);
            BlockPos head = at.relative(facing);
            level.setBlock(head, state.setValue(BedBlock.PART, BedPart.HEAD), 2);
        }
        if (state.getBlock() instanceof ChestBlock) {
            var entity = level.getBlockEntity(at);
            if (entity instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity chest) {
                chest.setLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_PLAINS_HOUSE, level.getRandom().nextLong());
            }
        }
        if (foundation && !(state.getBlock() instanceof StairBlock) && !(state.getBlock() instanceof DoorBlock)) {
            for (int dy = 1; dy < 12; dy++) {
                BlockPos below = at.below(dy);
                BlockState cur = level.getBlockState(below);
                if (!cur.isAir() && cur.getFluidState().isEmpty() && !(cur.getBlock() instanceof BushBlock) && !cur.is(net.minecraft.tags.BlockTags.LEAVES)) {
                    break;
                }
                level.setBlock(below, state.getBlock() instanceof StairBlock ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState(), 2);
            }
        }
    }

    public static <T extends Mob> T spawn(ServerLevel level, net.minecraft.world.entity.EntityType<T> type, BlockPos pos, CivilizationType civ) {
        T mob = type.create(level, EntitySpawnReason.STRUCTURE);
        if (mob == null) return null;
        BlockPos stand = pos;
        mob.snapTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0.0F, 0.0F);
        if (mob instanceof CivNpc npc) {
            npc.setCivilization(civ);
            npc.setHome(stand);
            npc.setPersistenceRequired();
        } else {
            mob.setPersistenceRequired();
        }
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(stand), EntitySpawnReason.STRUCTURE, null);
        level.addFreshEntity(mob);
        return mob;
    }

    private static void spawnLord(ServerLevel level, BlockPos pos, CivilizationType civ) {
        LordEntity lord = spawn(level, ModEntities.LORD.get(), pos.above(), civ);
        if (lord != null) lord.equipRoyal();
    }

    public static BlockPos surface(ServerLevel level, BlockPos pos) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return new BlockPos(pos.getX(), y, pos.getZ());
    }

    public static boolean dry(ServerLevel level, BlockPos pos) {
        BlockPos surface = surface(level, pos);
        return surface.getY() > level.getMinY() + 8
                && level.getFluidState(surface.below()).isEmpty()
                && !level.getBlockState(surface.below()).is(Blocks.WATER);
    }

    private static BlockState stair(Direction facing) {
        return Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing);
    }

    private static BlockState ladder(Direction facing) {
        return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing);
    }

    private static BlockState door(Direction facing) {
        return Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    }

    private static BlockState bed(Direction facing) {
        return Blocks.BED.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, BedPart.FOOT);
    }

    private static BlockState chest(Direction facing) {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
    }

    private static BlockState torch(Direction facing) {
        if (facing == null) return Blocks.TORCH.defaultBlockState();
        return Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, facing);
    }

    private static Map<String, BlockState> palette() {
        Map<String, BlockState> map = new HashMap<>();
        map.put("--", Blocks.AIR.defaultBlockState());
        map.put("Cs", Blocks.COBBLESTONE.defaultBlockState());
        map.put("Wa", Blocks.WATER.defaultBlockState());
        map.put("Dr", Blocks.DIRT.defaultBlockState());
        map.put("Sb", Blocks.STONE_BRICKS.defaultBlockState());
        map.put("So", Blocks.STONE.defaultBlockState());
        map.put("Pw", Blocks.OAK_PLANKS.defaultBlockState());
        map.put("Fw", Blocks.OAK_FENCE.defaultBlockState());
        map.put("Sw", Blocks.OAK_SLAB.defaultBlockState());
        map.put("Wp", Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
        map.put("Lg", Blocks.OAK_LOG.defaultBlockState());
        map.put("Ss", Blocks.STONE_SLAB.defaultBlockState());
        map.put("Gp", Blocks.GLASS_PANE.defaultBlockState());
        map.put("Gs", Blocks.GLOWSTONE.defaultBlockState());
        map.put("l^", ladder(Direction.NORTH));
        map.put("lv", ladder(Direction.SOUTH));
        map.put("l<", ladder(Direction.EAST));
        map.put("l>", ladder(Direction.WEST));
        map.put("Sv", stair(Direction.NORTH));
        map.put("S^", stair(Direction.SOUTH));
        map.put("S>", stair(Direction.EAST));
        map.put("S<", stair(Direction.WEST));
        map.put("bv", bed(Direction.NORTH));
        map.put("b^", bed(Direction.SOUTH));
        map.put("b>", bed(Direction.EAST));
        map.put("b<", bed(Direction.WEST));
        map.put("dv", door(Direction.NORTH));
        map.put("d^", door(Direction.SOUTH));
        map.put("d>", door(Direction.EAST));
        map.put("d<", door(Direction.WEST));
        map.put("cv", chest(Direction.NORTH));
        map.put("c^", chest(Direction.SOUTH));
        map.put("c>", chest(Direction.EAST));
        map.put("c<", chest(Direction.WEST));
        map.put("tv", torch(Direction.NORTH));
        map.put("t^", torch(Direction.SOUTH));
        map.put("t>", torch(Direction.EAST));
        map.put("t<", torch(Direction.WEST));
        map.put("t.", torch(null));
        map.put("Bs", Blocks.BOOKSHELF.defaultBlockState());
        map.put("Td", Blocks.OAK_TRAPDOOR.defaultBlockState());
        return map;
    }

    private static BlockState extra(String code) {
        return switch (code) {
            case "WW", "Pw" -> Blocks.OAK_PLANKS.defaultBlockState();
            case "BB" -> Blocks.BRICKS.defaultBlockState();
            case "NN", "SS" -> Blocks.STONE_BRICKS.defaultBlockState();
            case "GG" -> Blocks.GLASS.defaultBlockState();
            case "WL", "LW", "L " -> Blocks.OAK_LOG.defaultBlockState();
            case "ff", "F-" -> Blocks.OAK_FENCE.defaultBlockState();
            case "WC", "CW" -> Blocks.CRAFTING_TABLE.defaultBlockState();
            case "WS", "SW" -> Blocks.STONE.defaultBlockState();
            case "WG", "GW" -> Blocks.GLASS.defaultBlockState();
            case "W-", "-W", "W " -> Blocks.OAK_PLANKS.defaultBlockState();
            default -> null;
        };
    }
}
