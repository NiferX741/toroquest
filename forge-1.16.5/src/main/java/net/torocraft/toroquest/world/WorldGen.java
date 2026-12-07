package net.torocraft.toroquest.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.properties.BedPart;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.world.gen.Heightmap;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.entity.CivMember;
import net.torocraft.toroquest.entity.CivNpc;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class WorldGen {
    private static final Map<String, BlockState> PALETTE = palette();

    private WorldGen() {}

    public static void village(ServerWorld level, BlockPos center, CivilizationType civ) {
        village(level, center, civ, compoundFloor(level, center));
    }

    public static void village(ServerWorld level, BlockPos center, CivilizationType civ, int floor) {
        int guards = 0;
        int lords = 0;
        int shops = 0;
        guards = place(level, "keep", center, civ, Kind.KEEP, guards, floor);
        shops = place(level, "shop", center.offset(18, 0, 0), civ, Kind.SHOP, shops, floor);
        guards = place(level, "barracks", center.offset(-18, 0, 0), civ, Kind.GUARD, guards, floor);
        place(level, "cabin", center.offset(0, 0, 24), civ, Kind.NONE, guards, floor);
        guards = place(level, "guardTower", center.offset(0, 0, -16), civ, Kind.GUARD, guards, floor);
        guards = place(level, "guardTower2", center.offset(16, 0, 16), civ, Kind.GUARD, guards, floor);
        place(level, "trophy", center.offset(-16, 0, 16), civ, Kind.NONE, guards, floor);
        if (lords == 0) {
            spawnLord(level, new BlockPos(center.getX(), floor, center.getZ()), civ);
        }
        ToroQuest.LOG.info("Placed {} village at {}", civ, center);
    }

    /** Median natural ground inside a vanilla village, so the compound can share its street level. */
    public static int villageGround(ServerWorld level, int x0, int z0, int x1, int z1) {
        int minX = Math.min(x0, x1);
        int maxX = Math.max(x0, x1);
        int minZ = Math.min(z0, z1);
        int maxZ = Math.max(z0, z1);
        int[] heights = new int[256];
        int n = 0;
        for (int x = minX; x <= maxX && n < heights.length; x += 8) {
            for (int z = minZ; z <= maxZ && n < heights.length; z += 8) {
                int ground = groundY(level, x, z);
                if (ground > 0) heights[n++] = ground;
            }
        }
        if (n == 0) {
            int ground = groundY(level, (minX + maxX) / 2, (minZ + maxZ) / 2);
            return ground > 0 ? ground : level.getSeaLevel();
        }
        java.util.Arrays.sort(heights, 0, n);
        return heights[n / 2];
    }

    public static int columnGround(ServerWorld level, int x, int z) {
        return groundY(level, x, z);
    }

    private static int compoundFloor(ServerWorld level, BlockPos anchor) {
        int[] sample = sampleCompound(level, anchor);
        if (sample != null) return sample[sample.length - 1];
        int y = groundY(level, anchor.getX(), anchor.getZ());
        return y > 0 ? y : level.getSeaLevel();
    }

    /** Heights of the compound, last entry is the median. Null when fewer than half the columns are land or the rise is over 4. */
    private static int[] sampleCompound(ServerWorld level, BlockPos anchor) {
        int[] heights = new int[256];
        int n = 0;
        int samples = 0;
        for (int x = -18; x <= 26; x += 4) {
            for (int z = -16; z <= 38; z += 4) {
                samples++;
                int ground = groundY(level, anchor.getX() + x, anchor.getZ() + z);
                if (ground > 0 && n < heights.length) heights[n++] = ground;
            }
        }
        if (n < samples / 2) return null;
        java.util.Arrays.sort(heights, 0, n);
        if (heights[n - 1] - heights[0] > 4) return null;
        int[] packed = new int[n + 1];
        System.arraycopy(heights, 0, packed, 0, n);
        packed[n] = heights[n / 2];
        return packed;
    }

    public static void camp(ServerWorld level, BlockPos pos, CivilizationType enemy) {
        BlockPos origin = onHighest(level, pos, -3, 3, -3, 3);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                level.setBlock(origin.offset(x, -1, z), Blocks.COARSE_DIRT.defaultBlockState(), 2);
                if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                    level.setBlock(origin.offset(x, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(origin, Blocks.CAMPFIRE.defaultBlockState(), 2);
        level.setBlock(origin.offset(1, 0, 1), Blocks.RED_WOOL.defaultBlockState(), 2);
        level.setBlock(origin.offset(1, 1, 1), Blocks.RED_WOOL.defaultBlockState(), 2);
        for (int i = 0; i < 5; i++) {
            GuardEntity guard = spawn(level, ModEntities.GUARD.get(), origin.offset(i - 2, 1, -1), enemy);
            if (guard != null) {
                guard.equipGuard();
                guard.setEncampment(true);
            }
        }
    }

    /** @return the landmark to locate, or null when the site was rejected and nothing was built */
    public static BlockPos special(ServerWorld level, BlockPos pos, String type) {
        BlockPos placed = pos;
        if ("monolith".equals(type)) {
            placed = monolith(level, pos);
            if (placed == null) return null;
        }
        else if ("mage_tower".equals(type)) {
            placed = MageTower.generate(level, pos);
            if (placed == null) return null;
        }
        else if ("bastions_lair".equals(type)) {
            placed = BastionLair.generate(level, pos);
            if (placed == null) return null;
        } else if ("throne_room".equals(type)) {
            placed = ThroneRoom.generate(level, pos);
            if (placed == null) return null;
        }
        else if ("graveyard".equals(type)) {
            placed = Graveyard.generate(level, pos);
            if (placed == null) return null;
        }
        else return null;
        ToroQuest.LOG.info("Placed {} at {}", type, placed);
        return placed;
    }

    /** Obsidian pillar from the surface down to y=17, with the eye above it and a lava room beneath. */
    private static BlockPos monolith(ServerWorld level, BlockPos pos) {
        int monolithHeight = 4 + level.random.nextInt(5);
        BlockPos surface = monolithSurface(level, pos);
        if (surface == null) return null;
        BlockPos cursor = surface.above(monolithHeight - 1);
        while (cursor.getY() > 16) {
            level.setBlock(cursor, Blocks.OBSIDIAN.defaultBlockState(), 2);
            cursor = cursor.below();
        }
        spawn(level, ModEntities.MONOLITH_EYE.get(), surface.above(monolithHeight), null);
        monolithDungeon(level, surface.getX(), surface.getZ());
        return surface;
    }

    private static BlockPos monolithSurface(ServerWorld level, BlockPos start) {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                int wx = start.getX() + x;
                int wz = start.getZ() + z;
                int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, wx, wz) - 1;
                boolean found = false;
                while (y > 1) {
                    BlockState state = level.getBlockState(new BlockPos(wx, y, wz));
                    if (!state.getFluidState().isEmpty()) return null;
                    if (isSolidGround(state)) {
                        minY = Math.min(minY, y);
                        maxY = Math.max(maxY, y);
                        found = true;
                        break;
                    }
                    y--;
                }
                if (!found) return null;
            }
        }
        if (maxY - minY > 4) return null;
        return new BlockPos(start.getX(), minY, start.getZ());
    }

    private static void monolithDungeon(ServerWorld level, int xCenter, int zCenter) {
        int yMin = 10;
        int yMax = 16;
        for (int y = yMin; y <= yMax; y++) {
            for (int x = xCenter - 6; x <= xCenter + 6; x++) {
                for (int z = zCenter - 6; z <= zCenter + 6; z++) {
                    BlockState state;
                    if (y == yMax || y == yMin + 1) state = Blocks.LAVA.defaultBlockState();
                    else if (x == xCenter - 6 || x == xCenter + 6 || z == zCenter - 6 || z == zCenter + 6 || y == yMax - 1 || y == yMin) state = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                    else state = Blocks.AIR.defaultBlockState();
                    level.setBlock(new BlockPos(x, y, z), state, 2);
                }
            }
        }
        for (int x = xCenter - 5; x < xCenter + 6; x++) {
            for (int z = zCenter - 5; z < zCenter + 6; z++) {
                if (level.random.nextInt(100) < 3) {
                    BlockPos chest = new BlockPos(x, yMin + 1, z);
                    level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
                    if (level.getBlockEntity(chest) instanceof net.minecraft.tileentity.LockableLootTileEntity) {
                        ((net.minecraft.tileentity.LockableLootTileEntity) level.getBlockEntity(chest)).setLootTable(net.minecraft.loot.LootTables.END_CITY_TREASURE, level.random.nextLong());
                    }
                }
                if (level.random.nextInt(100) < 3) {
                    BlockPos spawner = new BlockPos(x, yMax - 1, z);
                    level.setBlock(spawner, Blocks.SPAWNER.defaultBlockState(), 2);
                    net.minecraft.tileentity.TileEntity tile = level.getBlockEntity(spawner);
                    if (tile instanceof net.minecraft.tileentity.MobSpawnerTileEntity) {
                        ((net.minecraft.tileentity.MobSpawnerTileEntity) tile).getSpawner().setEntityId(net.minecraft.entity.EntityType.MAGMA_CUBE);
                    }
                }
            }
        }
    }

    private enum Kind { KEEP, SHOP, GUARD, NONE }

    private static int place(ServerWorld level, String name, BlockPos around, CivilizationType civ, Kind kind, int spawned, int floor) {
        InputStream in = WorldGen.class.getClassLoader().getResourceAsStream("assets/toroquest/structures/" + name + ".txt");
        if (in == null) return spawned;
        java.util.List<java.util.List<String>> layers = new java.util.ArrayList<>();
        java.util.List<String> layer = new java.util.ArrayList<>();
        int width = 0;
        int depth = 0;
        boolean single = "cabin".equals(name);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("####")) {
                    layers.add(layer);
                    depth = Math.max(depth, layer.size());
                    layer = new java.util.ArrayList<>();
                    continue;
                }
                width = Math.max(width, single ? line.length() : line.length() / 2);
                layer.add(line);
            }
            if (!layer.isEmpty()) {
                layers.add(layer);
                depth = Math.max(depth, layer.size());
            }
        } catch (Exception e) {
            ToroQuest.LOG.warn("Failed to place {}", name, e);
            return spawned;
        }
        if (width <= 0 || depth <= 0 || layers.isEmpty()) return spawned;
        BlockPos origin = floor > 0
                ? foundation(level, around, 0, width - 1, 0, depth - 1, floor)
                : onHighest(level, around, 0, width - 1, 0, depth - 1);
        clearVegetation(level, origin, width, layers.size(), depth);
        int guards = spawned;
        java.util.List<BlockPos> doors = new java.util.ArrayList<>();
        for (int y = 0; y < layers.size(); y++) {
            java.util.List<String> rows = layers.get(y);
            for (int z = 0; z < rows.size(); z++) {
                String row = rows.get(z);
                if (single) {
                    for (int x = 0; x < row.length(); x++) {
                        BlockState state = cabinState(row.charAt(x));
                        if (state == null) continue;
                        BlockPos at = origin.offset(x, y, z);
                        placeBlock(level, at, state);
                        if (state.getBlock() instanceof DoorBlock) doors.add(at);
                    }
                } else {
                    char[] chars = row.toCharArray();
                    int x = 0;
                    for (int i = 0; i < chars.length - 1; i += 2) {
                        String code = "" + chars[i] + chars[i + 1];
                        BlockPos at = origin.offset(x, y, z);
                        if (code.equals("xx") || code.equals("x1") || code.equals("xl")) {
                            level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                            guards = marker(level, at, civ, kind, code, guards);
                        } else if (!code.equals("  ")) {
                            BlockState state = block(code);
                            if (state != null) {
                                placeBlock(level, at, state);
                                if (state.getBlock() instanceof DoorBlock) doors.add(at);
                            }
                        }
                        x++;
                    }
                }
            }
        }
        for (BlockPos door : doors) {
            BlockState lower = level.getBlockState(door);
            if (lower.getBlock() instanceof DoorBlock) {
                level.setBlock(door.above(), lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
            }
        }
        return guards;
    }

    /** Cabin maps are one character per block. The other buildings are two-character codes. */
    private static BlockState cabinState(char code) {
        switch (code) {
            case '-': return Blocks.AIR.defaultBlockState();
            case 'W': return Blocks.OAK_PLANKS.defaultBlockState();
            case 'p': return Blocks.OAK_PRESSURE_PLATE.defaultBlockState();
            case 'G': return Blocks.GLASS_PANE.defaultBlockState();
            case 'B': return Blocks.STONE_BRICKS.defaultBlockState();
            case 'c': return Blocks.CAULDRON.defaultBlockState();
            case 'f': return Blocks.FURNACE.defaultBlockState();
            case 'C': return chest(Direction.NORTH);
            case 'F': return Blocks.OAK_FENCE.defaultBlockState();
            case 'N':
            case '^': return stair(Direction.NORTH);
            case 'S':
            case 'v': return stair(Direction.SOUTH);
            case '>': return stair(Direction.EAST);
            case '<': return stair(Direction.WEST);
            case 'L': return Blocks.OAK_LOG.defaultBlockState();
            case 's': return Blocks.OAK_SLAB.defaultBlockState();
            case 'D': return door(Direction.NORTH);
            case 'T': return Blocks.TORCH.defaultBlockState();
            case 'b': return Blocks.BOOKSHELF.defaultBlockState();
            default: return null;
        }
    }

    private static int marker(ServerWorld level, BlockPos at, CivilizationType civ, Kind kind, String code, int guards) {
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

    private static BlockState block(String code) {
        BlockState state = PALETTE.get(code);
        return state != null ? state : extra(code);
    }

    private static void placeBlock(ServerWorld level, BlockPos at, BlockState state) {
        level.setBlock(at, state, 2);
        if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.FOOT) {
            Direction facing = state.getValue(BedBlock.FACING);
            BlockPos head = at.relative(facing);
            level.setBlock(head, state.setValue(BedBlock.PART, BedPart.HEAD), 2);
        }
        if (state.getBlock() instanceof ChestBlock) {
            net.minecraft.tileentity.TileEntity entity = level.getBlockEntity(at);
            if (entity instanceof net.minecraft.tileentity.LockableLootTileEntity) {
                net.minecraft.tileentity.LockableLootTileEntity chest = (net.minecraft.tileentity.LockableLootTileEntity) entity;
                chest.setLootTable(net.minecraft.loot.LootTables.VILLAGE_PLAINS_HOUSE, level.random.nextLong());
            }
        }
    }

    /** Cobble under one building so a two-block dip does not leave it hanging. The floor Y is shared by the compound. */
    private static BlockPos foundation(ServerWorld level, BlockPos pos, int x0, int x1, int z0, int z1, int floor) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int surface = groundY(level, pos.getX() + x, pos.getZ() + z);
                if (surface <= 0 || surface >= floor) continue;
                int from = Math.max(surface, floor - 8);
                for (int y = from; y < floor; y++) {
                    level.setBlock(new BlockPos(pos.getX() + x, y, pos.getZ() + z), Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
            }
        }
        return new BlockPos(pos.getX(), floor, pos.getZ());
    }

    /** Floor sits on the typical natural surface. Roofs and the high corner of a slope do not lift the building. */
    private static BlockPos onHighest(ServerWorld level, BlockPos pos, int x0, int x1, int z0, int z1) {
        int columns = (x1 - x0 + 1) * (z1 - z0 + 1);
        int[] ground = new int[columns];
        int[] heights = new int[columns];
        int n = 0;
        int index = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int column = groundY(level, pos.getX() + x, pos.getZ() + z);
                ground[index++] = column;
                if (column > 0) heights[n++] = column;
            }
        }
        if (n == 0) return new BlockPos(pos.getX(), level.getSeaLevel(), pos.getZ());
        java.util.Arrays.sort(heights, 0, n);
        int floor = heights[n / 2];
        index = 0;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int surface = ground[index++];
                if (surface <= 0 || surface >= floor) continue;
                int from = Math.max(surface, floor - 6);
                for (int y = from; y < floor; y++) {
                    level.setBlock(new BlockPos(pos.getX() + x, y, pos.getZ() + z), Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
            }
        }
        return new BlockPos(pos.getX(), floor, pos.getZ());
    }

    /** Air-block Y just above dirt, grass or stone. Walks through roofs, leaves and logs. -1 over deep water. */
    private static int groundY(ServerWorld level, int x, int z) {
        int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int floor = Math.max(2, y - 16);
        boolean wet = false;
        while (y > floor) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.getFluidState().isEmpty()) wet = true;
            if (isNaturalGround(state)) return wet ? -1 : y + 1;
            y--;
        }
        return -1;
    }

    private static boolean isSolidGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) return false;
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) return false;
        if (state.getBlock() instanceof BushBlock) return false;
        return state.getMaterial().isSolid();
    }

    private static boolean isNaturalGround(BlockState state) {
        net.minecraft.block.Block block = state.getBlock();
        if (block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE
                || block == Blocks.DIRT || block == Blocks.GRASS_BLOCK || block == Blocks.COARSE_DIRT
                || block == Blocks.PODZOL || block == Blocks.MYCELIUM || block == Blocks.FARMLAND
                || block == Blocks.GRASS_PATH || block == Blocks.SAND || block == Blocks.RED_SAND
                || block == Blocks.GRAVEL || block == Blocks.SANDSTONE || block == Blocks.RED_SANDSTONE
                || block == Blocks.CLAY || block == Blocks.SNOW_BLOCK || block == Blocks.ICE
                || block == Blocks.PACKED_ICE || block == Blocks.BLUE_ICE || block == Blocks.TERRACOTTA) {
            return true;
        }
        net.minecraft.util.ResourceLocation name = block.getRegistryName();
        return name != null && name.getPath().endsWith("_terracotta") && !name.getPath().contains("glazed");
    }

    private static void clearVegetation(ServerWorld level, BlockPos origin, int width, int height, int depth) {
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                for (int y = 0; y < height; y++) {
                    BlockPos at = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(at);
                    if (state.isAir()) continue;
                    if (state.getBlock() instanceof BushBlock || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) {
                        level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    public static <T extends MobEntity> T spawn(ServerWorld level, net.minecraft.entity.EntityType<T> type, BlockPos pos, CivilizationType civ) {
        T mob = type.create(level);
        if (mob == null) return null;
        BlockPos stand = pos;
        mob.moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0, 0);
        if (mob instanceof CivMember) {
            ((CivMember) mob).setCivilization(civ);
        }
        if (mob instanceof CivNpc) {
            ((CivNpc) mob).setHome(stand);
        }
        mob.setPersistenceRequired();
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(stand), SpawnReason.STRUCTURE, null, null);
        level.addFreshEntity(mob);
        return mob;
    }

    private static void spawnLord(ServerWorld level, BlockPos pos, CivilizationType civ) {
        LordEntity lord = spawn(level, ModEntities.LORD.get(), pos.above(), civ);
        if (lord != null) lord.equipRoyal();
    }

    public static BlockPos surface(ServerWorld level, BlockPos pos) {
        int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return new BlockPos(pos.getX(), y, pos.getZ());
    }

    /** Nearest dry column to the province center, a few chunks out if the center itself is water. */
    public static BlockPos villageSite(ServerWorld level, BlockPos center) {
        for (int radius = 0; radius <= 6; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos pos = center.offset(dx * 16, 0, dz * 16);
                    if (dry(level, pos)) return pos;
                }
            }
        }
        return null;
    }

    public static boolean dry(ServerWorld level, BlockPos pos) {
        BlockPos surface = surface(level, pos);
        return surface.getY() > 8
                && level.getFluidState(surface.below()).isEmpty()
                && !level.getBlockState(surface.below()).is(Blocks.WATER);
    }

    private static BlockState stair(Direction facing) {
        return Blocks.OAK_STAIRS.defaultBlockState().setValue(StairsBlock.FACING, facing);
    }

    private static BlockState ladder(Direction facing) {
        return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing);
    }

    private static BlockState door(Direction facing) {
        return Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    }

    private static BlockState bed(Direction facing) {
        return Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, BedPart.FOOT);
    }

    private static BlockState chest(Direction facing) {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
    }

    private static BlockState torch(Direction facing) {
        if (facing == null) return Blocks.TORCH.defaultBlockState();
        return Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.block.WallTorchBlock.FACING, facing);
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
        // ^ points up the plan (north) and v points down it (south). The 1.12 palette had these two swapped,
        // so every north and south step faced out of the building.
        map.put("Sv", stair(Direction.SOUTH));
        map.put("S^", stair(Direction.NORTH));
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
        if ("WW".equals(code) || "Pw".equals(code) || "W-".equals(code) || "-W".equals(code) || "W ".equals(code)) return Blocks.OAK_PLANKS.defaultBlockState();
        if ("BB".equals(code)) return Blocks.BRICKS.defaultBlockState();
        if ("NN".equals(code) || "SS".equals(code)) return Blocks.STONE_BRICKS.defaultBlockState();
        if ("GG".equals(code) || "WG".equals(code) || "GW".equals(code)) return Blocks.GLASS.defaultBlockState();
        if ("WL".equals(code) || "LW".equals(code) || "L ".equals(code)) return Blocks.OAK_LOG.defaultBlockState();
        if ("ff".equals(code) || "F-".equals(code)) return Blocks.OAK_FENCE.defaultBlockState();
        if ("WC".equals(code) || "CW".equals(code)) return Blocks.CRAFTING_TABLE.defaultBlockState();
        if ("WS".equals(code) || "SW".equals(code)) return Blocks.STONE.defaultBlockState();
        return null;
    }
}
