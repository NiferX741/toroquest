package net.torocraft.toroquest;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.torocraft.toroquest.block.ToroSpawnerBlock;
import net.torocraft.toroquest.block.ToroSpawnerBlockEntity;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ToroQuest.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ToroQuest.MODID);

    public static final RegistryObject<Block> TORO_SPAWNER = BLOCKS.register("torospawnerblock", ToroSpawnerBlock::new);
    public static final RegistryObject<BlockEntityType<ToroSpawnerBlockEntity>> TORO_SPAWNER_ENTITY = BLOCK_ENTITIES.register("torospawnerblock",
            () -> BlockEntityType.Builder.of(ToroSpawnerBlockEntity::new, TORO_SPAWNER.get()).build(null));

    private ModBlocks() {}
}
