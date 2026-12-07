package net.torocraft.toroquest.civilization;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.torocraft.toroquest.Config;

import java.util.ArrayList;
import java.util.List;

/** Tracks which villages and special structures have already been placed. */
public class CivWorldData extends SavedData {
    public static final String ID = "toroquest_world";
    private final List<Placed> structures = new ArrayList<>();
    private final List<long[]> villages = new ArrayList<>();

    public static CivWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CivWorldData::load, CivWorldData::new, ID);
    }

    public static CivWorldData load(CompoundTag tag) {
        CivWorldData data = new CivWorldData();
        ListTag list = tag.getList("structures", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            data.structures.add(new Placed(c.getString("type"), c.getInt("x"), c.getInt("z")));
        }
        ListTag villages = tag.getList("villages", Tag.TAG_COMPOUND);
        for (int i = 0; i < villages.size(); i++) {
            CompoundTag c = villages.getCompound(i);
            data.villages.add(new long[]{c.getInt("x"), c.getInt("z")});
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Placed placed : structures) {
            CompoundTag c = new CompoundTag();
            c.putString("type", placed.type);
            c.putInt("x", placed.chunkX);
            c.putInt("z", placed.chunkZ);
            list.add(c);
        }
        tag.put("structures", list);
        ListTag villageList = new ListTag();
        for (long[] cell : villages) {
            CompoundTag c = new CompoundTag();
            c.putInt("x", (int) cell[0]);
            c.putInt("z", (int) cell[1]);
            villageList.add(c);
        }
        tag.put("villages", villageList);
        return tag;
    }

    public boolean villageExists(int cellX, int cellZ) {
        for (long[] cell : villages) {
            if (cell[0] == cellX && cell[1] == cellZ) {
                return true;
            }
        }
        return false;
    }

    public void markVillage(int cellX, int cellZ) {
        if (!villageExists(cellX, cellZ)) {
            villages.add(new long[]{cellX, cellZ});
            setDirty();
        }
    }

    public boolean tryPlaceStructure(String type, int chunkX, int chunkZ) {
        for (Placed placed : structures) {
            if (dist2(placed.chunkX, placed.chunkZ, chunkX, chunkZ) < Config.structureMinDistance()) {
                return false;
            }
            if (placed.type.equals(type) && dist2(placed.chunkX, placed.chunkZ, chunkX, chunkZ) < Config.structureMinDistanceBetweenSame()) {
                return false;
            }
        }
        structures.add(new Placed(type, chunkX, chunkZ));
        setDirty();
        return true;
    }

    public BlockPos findStructure(String type) {
        for (int i = structures.size() - 1; i >= 0; i--) {
            Placed placed = structures.get(i);
            if (placed.type.equals(type)) {
                return new BlockPos(placed.chunkX * 16, 0, placed.chunkZ * 16);
            }
        }
        return null;
    }

    private static int dist2(int ax, int az, int bx, int bz) {
        int dx = ax - bx;
        int dz = az - bz;
        return dx * dx + dz * dz;
    }

    private record Placed(String type, int chunkX, int chunkZ) {}
}
