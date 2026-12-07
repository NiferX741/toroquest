package net.torocraft.toroquest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import net.torocraft.toroquest.ModBlocks;

import java.util.ArrayList;
import java.util.List;

/** Invisible spawner used by villages. It fires once when a player walks into range, then removes itself. */
public class ToroSpawnerBlockEntity extends BlockEntity {
    private int triggerDistance = 60;
    private int spawnRadius;
    private final List<String> entityIds = new ArrayList<>();
    private final List<String> entityTags = new ArrayList<>();
    private ItemStack helmet = ItemStack.EMPTY;
    private ItemStack chestplate = ItemStack.EMPTY;
    private ItemStack leggings = ItemStack.EMPTY;
    private ItemStack boots = ItemStack.EMPTY;

    public ToroSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.TORO_SPAWNER_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, ToroSpawnerBlockEntity spawner) {
        if (level.getGameTime() % 20L != 0L) return;
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, spawner.triggerDistance, false) == null) return;
        List<String> ids = spawner.entityIds.isEmpty() ? List.of("toroquest:guard") : spawner.entityIds;
        for (String id : ids) {
            spawner.spawn(level, id);
        }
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

    private void spawn(Level level, String id) {
        ResourceLocation name = ResourceLocation.tryParse(id.contains(":") ? id : "toroquest:" + id);
        if (name == null) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(name);
        if (type == null) return;
        BlockPos at = findSpawn(level);
        Entity entity = type.create(level);
        if (!(entity instanceof LivingEntity living)) return;
        living.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360f, 0);
        if (living instanceof Mob mob && level instanceof net.minecraft.server.level.ServerLevel server) {
            mob.finalizeSpawn(server, server.getCurrentDifficultyAt(at), MobSpawnType.SPAWNER, null, null);
            mob.setPersistenceRequired();
            if (!helmet.isEmpty()) mob.setItemSlot(EquipmentSlot.HEAD, helmet.copy());
            if (!chestplate.isEmpty()) mob.setItemSlot(EquipmentSlot.CHEST, chestplate.copy());
            if (!leggings.isEmpty()) mob.setItemSlot(EquipmentSlot.LEGS, leggings.copy());
            if (!boots.isEmpty()) mob.setItemSlot(EquipmentSlot.FEET, boots.copy());
        }
        for (String tag : entityTags) living.addTag(tag);
        level.addFreshEntity(living);
    }

    private BlockPos findSpawn(Level level) {
        if (spawnRadius < 1) return worldPosition;
        for (int attempt = 0; attempt < 10; attempt++) {
            int distance = level.random.nextInt(spawnRadius);
            double degrees = Math.toRadians(level.random.nextInt(360));
            int x = (int) Math.round(distance * Math.cos(degrees));
            int z = (int) Math.round(distance * Math.sin(degrees));
            BlockPos cursor = worldPosition.offset(x, -3, z);
            boolean ground = false;
            int air = 0;
            for (int y = 0; y < 14; y++) {
                BlockState state = level.getBlockState(cursor);
                if (state.isSolidRender(level, cursor) && !state.is(net.minecraft.tags.BlockTags.LEAVES)) {
                    ground = true;
                    air = 0;
                } else if (state.isAir()) {
                    air++;
                    if (ground && air >= 2) return cursor.below();
                }
                cursor = cursor.above();
            }
        }
        return worldPosition;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        triggerDistance = tag.getInt("trigger_distance");
        if (triggerDistance <= 0) triggerDistance = 60;
        spawnRadius = tag.getInt("spawn_radius");
        entityIds.clear();
        ListTag ids = tag.getList("entity_ids", Tag.TAG_STRING);
        for (int i = 0; i < ids.size(); i++) entityIds.add(ids.getString(i));
        entityTags.clear();
        ListTag tags = tag.getList("entity_tags", Tag.TAG_STRING);
        for (int i = 0; i < tags.size(); i++) entityTags.add(tags.getString(i));
        helmet = readStack(tag, "helment");
        chestplate = readStack(tag, "chestplate");
        leggings = readStack(tag, "leggings");
        boots = readStack(tag, "boots");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("trigger_distance", triggerDistance);
        tag.putInt("spawn_radius", spawnRadius);
        ListTag ids = new ListTag();
        for (String id : entityIds) ids.add(StringTag.valueOf(id));
        tag.put("entity_ids", ids);
        ListTag tags = new ListTag();
        for (String value : entityTags) tags.add(StringTag.valueOf(value));
        tag.put("entity_tags", tags);
        writeStack(tag, "helment", helmet);
        writeStack(tag, "chestplate", chestplate);
        writeStack(tag, "leggings", leggings);
        writeStack(tag, "boots", boots);
    }

    private static ItemStack readStack(CompoundTag tag, String key) {
        return tag.contains(key) ? ItemStack.of(tag.getCompound(key)) : ItemStack.EMPTY;
    }

    private static void writeStack(CompoundTag tag, String key, ItemStack stack) {
        if (!stack.isEmpty()) tag.put(key, stack.save(new CompoundTag()));
    }
}
