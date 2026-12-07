package net.torocraft.toroquest.civilization;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.torocraft.toroquest.Config;

import java.util.Random;

/** A civilization province. Identity is derived from the world seed so it is stable without extra storage. */
public final class Province {
    public final int cellX;
    public final int cellZ;
    public final int centerChunkX;
    public final int centerChunkZ;
    public final CivilizationType civilization;
    public final String name;

    public Province(int cellX, int cellZ, int centerChunkX, int centerChunkZ, CivilizationType civilization, String name) {
        this.cellX = cellX;
        this.cellZ = cellZ;
        this.centerChunkX = centerChunkX;
        this.centerChunkZ = centerChunkZ;
        this.civilization = civilization;
        this.name = name;
    }

    public BlockPos center() {
        return new BlockPos(centerChunkX * 16 + 8, 0, centerChunkZ * 16 + 8);
    }

    public boolean containsChunk(int chunkX, int chunkZ) {
        int size = Config.provinceSizeChunks();
        return Math.floorDiv(chunkX, size) == cellX && Math.floorDiv(chunkZ, size) == cellZ;
    }

    public static Province at(ServerLevel level, BlockPos pos) {
        return atChunk(level, pos.getX() >> 4, pos.getZ() >> 4);
    }

    public static Province atChunk(ServerLevel level, int chunkX, int chunkZ) {
        if (!level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            return null;
        }
        int size = Config.provinceSizeChunks();
        int cellX = Math.floorDiv(chunkX, size);
        int cellZ = Math.floorDiv(chunkZ, size);
        long seed = level.getSeed() ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L);
        Random random = new Random(seed);
        CivilizationType civ = CivilizationType.values()[random.nextInt(CivilizationType.values().length)];
        String name = ProvinceNames.random(random);
        int centerX = cellX * size + size / 2;
        int centerZ = cellZ * size + size / 2;
        return new Province(cellX, cellZ, centerX, centerZ, civ, name);
    }

    public Province offsetCells(ServerLevel level, int dx, int dz) {
        int size = Config.provinceSizeChunks();
        int chunkX = (cellX + dx) * size + size / 2;
        int chunkZ = (cellZ + dz) * size + size / 2;
        return atChunk(level, chunkX, chunkZ);
    }
}
