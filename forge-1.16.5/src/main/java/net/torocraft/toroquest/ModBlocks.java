package net.torocraft.toroquest;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;
import net.torocraft.toroquest.block.ToroSpawnerBlock;
import net.torocraft.toroquest.block.ToroSpawnerTile;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ToroQuest.MODID);
    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, ToroQuest.MODID);

    public static final RegistryObject<Block> TORO_SPAWNER = BLOCKS.register("torospawnerblock", ToroSpawnerBlock::new);
    public static final RegistryObject<TileEntityType<ToroSpawnerTile>> TORO_SPAWNER_ENTITY = BLOCK_ENTITIES.register("torospawnerblock",
            () -> TileEntityType.Builder.of(ToroSpawnerTile::new, TORO_SPAWNER.get()).build(null));

    private ModBlocks() {}
}
