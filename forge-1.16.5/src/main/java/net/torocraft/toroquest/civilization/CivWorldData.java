package net.torocraft.toroquest.civilization;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;
import net.torocraft.toroquest.Config;

import java.util.ArrayList;
import java.util.List;

/** Tracks which villages and special structures have already been placed. */
public class CivWorldData extends WorldSavedData {
    public static final String ID = "toroquest_world";
    private final List<Placed> structures = new ArrayList<>();
    private final List<long[]> villages = new ArrayList<>();
    private final List<long[]> vanillaVillages = new ArrayList<>();

    public CivWorldData() {
        super(ID);
    }

    public static CivWorldData get(ServerWorld level) {
        return level.getDataStorage().computeIfAbsent(CivWorldData::new, ID);
    }

    @Override
    public void load(CompoundNBT tag) {
        structures.clear();
        villages.clear();
        vanillaVillages.clear();
        ListNBT list = tag.getList("structures", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT c = list.getCompound(i);
            int chunkX = c.getInt("x");
            int chunkZ = c.getInt("z");
            int blockX = c.contains("bx") ? c.getInt("bx") : chunkX * 16 + 8;
            int blockZ = c.contains("bz") ? c.getInt("bz") : chunkZ * 16 + 8;
            structures.add(new Placed(c.getString("type"), chunkX, chunkZ, blockX, blockZ));
        }
        ListNBT villageList = tag.getList("villages", 10);
        for (int i = 0; i < villageList.size(); i++) {
            CompoundNBT c = villageList.getCompound(i);
            villages.add(new long[]{c.getInt("x"), c.getInt("z")});
        }
        ListNBT vanillaList = tag.getList("villageCompounds", 10);
        for (int i = 0; i < vanillaList.size(); i++) {
            CompoundNBT c = vanillaList.getCompound(i);
            vanillaVillages.add(new long[]{c.getInt("x"), c.getInt("z")});
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        ListNBT list = new ListNBT();
        for (Placed placed : structures) {
            CompoundNBT c = new CompoundNBT();
            c.putString("type", placed.type);
            c.putInt("x", placed.chunkX);
            c.putInt("z", placed.chunkZ);
            c.putInt("bx", placed.blockX);
            c.putInt("bz", placed.blockZ);
            list.add(c);
        }
        tag.put("structures", list);
        ListNBT villageList = new ListNBT();
        for (long[] cell : villages) {
            CompoundNBT c = new CompoundNBT();
            c.putInt("x", (int) cell[0]);
            c.putInt("z", (int) cell[1]);
            villageList.add(c);
        }
        tag.put("villages", villageList);
        ListNBT vanillaList = new ListNBT();
        for (long[] cell : vanillaVillages) {
            CompoundNBT c = new CompoundNBT();
            c.putInt("x", (int) cell[0]);
            c.putInt("z", (int) cell[1]);
            vanillaList.add(c);
        }
        tag.put("villageCompounds", vanillaList);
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

    /** The chunk that owns a vanilla village start. One ToroQuest village is placed beside each. */
    public boolean vanillaVillagePlaced(int chunkX, int chunkZ) {
        for (long[] cell : vanillaVillages) {
            if (cell[0] == chunkX && cell[1] == chunkZ) {
                return true;
            }
        }
        return false;
    }

    public void markVanillaVillage(int chunkX, int chunkZ) {
        if (!vanillaVillagePlaced(chunkX, chunkZ)) {
            vanillaVillages.add(new long[]{chunkX, chunkZ});
            setDirty();
        }
    }

    public boolean canPlaceStructure(String type, int chunkX, int chunkZ) {
        for (Placed placed : structures) {
            if (dist2(placed.chunkX, placed.chunkZ, chunkX, chunkZ) < Config.structureMinDistance()) {
                return false;
            }
            if (placed.type.equals(type) && dist2(placed.chunkX, placed.chunkZ, chunkX, chunkZ) < Config.structureMinDistanceBetweenSame()) {
                return false;
            }
        }
        return true;
    }

    public void markStructure(String type, int chunkX, int chunkZ, int blockX, int blockZ) {
        structures.add(new Placed(type, chunkX, chunkZ, blockX, blockZ));
        setDirty();
    }

    public BlockPos findStructure(String type) {
        for (int i = structures.size() - 1; i >= 0; i--) {
            Placed placed = structures.get(i);
            if (placed.type.equals(type)) {
                return new BlockPos(placed.blockX, 0, placed.blockZ);
            }
        }
        return null;
    }

    /** Nearest already-generated structure of this type, or null. */
    public BlockPos nearestStructure(String type, int fromX, int fromZ) {
        BlockPos best = null;
        long bestDist = Long.MAX_VALUE;
        for (Placed placed : structures) {
            if (!type.equals(placed.type)) continue;
            long dx = (long) placed.blockX - fromX;
            long dz = (long) placed.blockZ - fromZ;
            long dist = dx * dx + dz * dz;
            if (dist < bestDist) {
                bestDist = dist;
                best = new BlockPos(placed.blockX, 0, placed.blockZ);
            }
        }
        return best;
    }

    private static int dist2(int ax, int az, int bx, int bz) {
        int dx = ax - bx;
        int dz = az - bz;
        return dx * dx + dz * dz;
    }

    private static final class Placed {
        final String type;
        final int chunkX;
        final int chunkZ;
        final int blockX;
        final int blockZ;
        Placed(String type, int chunkX, int chunkZ, int blockX, int blockZ) {
            this.type = type;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.blockX = blockX;
            this.blockZ = blockZ;
        }
    }
}
