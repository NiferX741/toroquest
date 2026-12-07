package net.torocraft.toroquest.block;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;
import net.torocraft.toroquest.ModBlocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ToroSpawnerTile extends TileEntity implements ITickableTileEntity {
    private int triggerDistance = 60;
    private int spawnRadius;
    private final List<String> entityIds = new ArrayList<String>();
    private final List<String> entityTags = new ArrayList<String>();
    private ItemStack helmet = ItemStack.EMPTY;
    private ItemStack chestplate = ItemStack.EMPTY;
    private ItemStack leggings = ItemStack.EMPTY;
    private ItemStack boots = ItemStack.EMPTY;

    public ToroSpawnerTile() {
        super(ModBlocks.TORO_SPAWNER_ENTITY.get());
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide || level.getGameTime() % 20L != 0L) return;
        BlockPos pos = getBlockPos();
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, triggerDistance, false) == null) return;
        List<String> ids = entityIds.isEmpty() ? Collections.singletonList("toroquest:guard") : entityIds;
        for (int i = 0; i < ids.size(); i++) spawn(ids.get(i));
        level.removeBlock(pos, false);
    }

    public void setTriggerDistance(int triggerDistance) {
        this.triggerDistance = triggerDistance;
        setChanged();
    }

    public void setSpawnRadius(int spawnRadius) {
        this.spawnRadius = spawnRadius;
        setChanged();
    }

    public void setEntityIds(List<String> ids) {
        entityIds.clear();
        entityIds.addAll(ids);
        setChanged();
    }

    private void spawn(String id) {
        String key = id.indexOf(':') >= 0 ? id : "toroquest:" + id;
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(key));
        if (type == null || level == null) return;
        BlockPos at = findSpawn();
        Entity entity = type.create(level);
        if (!(entity instanceof LivingEntity)) return;
        LivingEntity living = (LivingEntity) entity;
        living.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360f, 0);
        if (living instanceof MobEntity && level instanceof ServerWorld) {
            MobEntity mob = (MobEntity) living;
            ServerWorld server = (ServerWorld) level;
            mob.finalizeSpawn(server, server.getCurrentDifficultyAt(at), SpawnReason.SPAWNER, null, null);
            mob.setPersistenceRequired();
            if (!helmet.isEmpty()) mob.setItemSlot(EquipmentSlotType.HEAD, helmet.copy());
            if (!chestplate.isEmpty()) mob.setItemSlot(EquipmentSlotType.CHEST, chestplate.copy());
            if (!leggings.isEmpty()) mob.setItemSlot(EquipmentSlotType.LEGS, leggings.copy());
            if (!boots.isEmpty()) mob.setItemSlot(EquipmentSlotType.FEET, boots.copy());
        }
        for (int i = 0; i < entityTags.size(); i++) living.addTag(entityTags.get(i));
        level.addFreshEntity(living);
    }

    private BlockPos findSpawn() {
        BlockPos origin = getBlockPos();
        if (spawnRadius < 1 || level == null) return origin;
        for (int attempt = 0; attempt < 10; attempt++) {
            int distance = level.random.nextInt(spawnRadius);
            double degrees = Math.toRadians(level.random.nextInt(360));
            int x = (int) Math.round(distance * Math.cos(degrees));
            int z = (int) Math.round(distance * Math.sin(degrees));
            BlockPos cursor = origin.offset(x, -3, z);
            boolean ground = false;
            int air = 0;
            for (int y = 0; y < 14; y++) {
                BlockState state = level.getBlockState(cursor);
                if (!state.isAir() && state.isSolidRender(level, cursor)) {
                    ground = true;
                    air = 0;
                } else if (state.isAir()) {
                    air++;
                    if (ground && air >= 2) return cursor.below();
                }
                cursor = cursor.above();
            }
        }
        return origin;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        triggerDistance = tag.getInt("trigger_distance");
        if (triggerDistance <= 0) triggerDistance = 60;
        spawnRadius = tag.getInt("spawn_radius");
        entityIds.clear();
        ListNBT ids = tag.getList("entity_ids", 8);
        for (int i = 0; i < ids.size(); i++) entityIds.add(ids.getString(i));
        entityTags.clear();
        ListNBT tags = tag.getList("entity_tags", 8);
        for (int i = 0; i < tags.size(); i++) entityTags.add(tags.getString(i));
        helmet = readStack(tag, "helment");
        chestplate = readStack(tag, "chestplate");
        leggings = readStack(tag, "leggings");
        boots = readStack(tag, "boots");
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putInt("trigger_distance", triggerDistance);
        tag.putInt("spawn_radius", spawnRadius);
        ListNBT ids = new ListNBT();
        for (int i = 0; i < entityIds.size(); i++) ids.add(StringNBT.valueOf(entityIds.get(i)));
        tag.put("entity_ids", ids);
        ListNBT tags = new ListNBT();
        for (int i = 0; i < entityTags.size(); i++) tags.add(StringNBT.valueOf(entityTags.get(i)));
        tag.put("entity_tags", tags);
        writeStack(tag, "helment", helmet);
        writeStack(tag, "chestplate", chestplate);
        writeStack(tag, "leggings", leggings);
        writeStack(tag, "boots", boots);
        return tag;
    }

    private static ItemStack readStack(CompoundNBT tag, String key) {
        return tag.contains(key) ? ItemStack.of(tag.getCompound(key)) : ItemStack.EMPTY;
    }

    private static void writeStack(CompoundNBT tag, String key, ItemStack stack) {
        if (!stack.isEmpty()) tag.put(key, stack.save(new CompoundNBT()));
    }
}
