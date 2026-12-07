package net.torocraft.toroquest.civilization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ToroQuest;

import java.util.ArrayList;
import java.util.List;

/** Tracks which villages and special structures have already been placed. */
public class CivWorldData extends SavedData {
    public static final Codec<CivWorldData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("structures").forGetter(CivWorldData::structureRows),
            Codec.LONG.listOf().fieldOf("villages").forGetter(CivWorldData::villageRows)
    ).apply(instance, CivWorldData::from));
    public static final SavedDataType<CivWorldData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ToroQuest.MODID, "world"),
            CivWorldData::new,
            CODEC,
            DataFixTypes.LEVEL);

    private final List<Placed> structures = new ArrayList<>();
    private final List<long[]> villages = new ArrayList<>();

    public static CivWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private static CivWorldData from(List<String> structures, List<Long> villages) {
        CivWorldData data = new CivWorldData();
        for (String row : structures) {
            String[] parts = row.split(",", 3);
            if (parts.length == 3) {
                data.structures.add(new Placed(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
            }
        }
        for (long packed : villages) {
            data.villages.add(new long[]{(int) (packed >> 32), (int) packed});
        }
        return data;
    }

    private List<String> structureRows() {
        List<String> rows = new ArrayList<>();
        for (Placed placed : structures) {
            rows.add(placed.type + "," + placed.chunkX + "," + placed.chunkZ);
        }
        return rows;
    }

    private List<Long> villageRows() {
        List<Long> rows = new ArrayList<>();
        for (long[] cell : villages) {
            rows.add((cell[0] << 32) | (cell[1] & 0xFFFFFFFFL));
        }
        return rows;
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
