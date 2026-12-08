package net.torocraft.toroquest;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import net.torocraft.toroquest.civilization.CivWorldData;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.entity.BasEntity;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.entity.SentryEntity;
import net.torocraft.toroquest.entity.ShopkeeperEntity;
import net.torocraft.toroquest.entity.ToroEntity;
import net.torocraft.toroquest.quest.Advancements;
import net.torocraft.toroquest.quest.QuestLogic;
import net.torocraft.toroquest.world.WorldGen;

import java.util.ArrayDeque;
import java.util.Queue;

public class GameEvents {
    private static final Queue<Pending> QUEUE = new ArrayDeque<>();
    private static final String[] STRUCTURES = {"monolith", "bastions_lair", "mage_tower", "throne_room", "graveyard"};

    @SubscribeEvent
    public void chunk(ChunkEvent.Load event) {
        if (!(event.getWorld() instanceof ServerWorld)) return; ServerWorld level = (ServerWorld) event.getWorld();
        if (!level.dimension().equals(World.OVERWORLD)) return;
        int chunkX = event.getChunk().getPos().x;
        int chunkZ = event.getChunk().getPos().z;
        if (event.getChunk().getInhabitedTime() == 0) {
            QUEUE.add(new Pending(level.dimension(), chunkX, chunkZ));
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        int budget = 2;
        while (budget-- > 0 && !QUEUE.isEmpty()) {
            Pending pending = QUEUE.poll();
            ServerWorld level = server.getLevel(pending.dimension);
            if (level == null) continue;
            work(level, pending);
        }
    }

    private void work(ServerWorld level, Pending pending) {
        int chunkX = pending.chunkX;
        int chunkZ = pending.chunkZ;
        CivWorldData data = CivWorldData.get(level);
        if (chunkX < 4 && chunkZ < 4) return;
        if (level.random.nextInt(Config.structureSpawnChance()) != 0) return;
        String type = STRUCTURES[level.random.nextInt(STRUCTURES.length)];
        if (!data.canPlaceStructure(type, chunkX, chunkZ)) return;
        BlockPos pos = new BlockPos(chunkX * 16 + level.random.nextInt(16), 0, chunkZ * 16 + level.random.nextInt(16));
        if (!WorldGen.dry(level, pos)) return;
        BlockPos placed = WorldGen.special(level, pos, type);
        if (placed == null) return;
        data.markStructure(type, chunkX, chunkZ, placed.getX(), placed.getZ());
    }

    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        PlayerEntity player = event.player;
        if (player.level.isClientSide || !(player instanceof ServerPlayerEntity)) return; ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        if (serverPlayer.tickCount % 20 != 0) return;
        ModItems.tickReinforced(serverPlayer);
        QuestLogic.noteExplore(serverPlayer);
        Province province = Province.at((ServerWorld) serverPlayer.level, serverPlayer.blockPosition());
        PlayerCiv.get(serverPlayer).ifPresent(civ -> {
            int cellX = province == null ? Integer.MIN_VALUE : province.cellX;
            int cellZ = province == null ? Integer.MIN_VALUE : province.cellZ;
            boolean changed = cellX != civ.lastCellX || cellZ != civ.lastCellZ;
            if (!changed) return;
            if (civ.inside && civ.lastCellX != Integer.MIN_VALUE) {
                Province previous = Province.atChunk((ServerWorld) serverPlayer.level, civ.lastCellX * Config.provinceSizeChunks() + 1, civ.lastCellZ * Config.provinceSizeChunks() + 1);
                if (previous != null) {
                    serverPlayer.displayClientMessage(message(serverPlayer, previous, false), false);
                }
            }
            civ.lastCellX = cellX;
            civ.lastCellZ = cellZ;
            civ.inside = province != null;
            if (province != null) {
                serverPlayer.displayClientMessage(message(serverPlayer, province, true), false);
                QuestLogic.noteCourier(serverPlayer);
                maybeSentry(serverPlayer, province);
            }
            PlayerCiv.sync(serverPlayer);
        });
        if (serverPlayer.tickCount % 200 == 0) {
            wild(serverPlayer);
        }
    }

    /** Houses placed by the village itself spawn without gear. Dress them once, from the province they stand in. */
    @SubscribeEvent
    public void join(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide() || !(event.getWorld() instanceof ServerWorld)) return;
        ServerWorld level = (ServerWorld) event.getWorld();
        if (event.getEntity() instanceof GuardEntity && !(event.getEntity() instanceof BasEntity)) {
            GuardEntity guard = (GuardEntity) event.getEntity();
            if (!guard.needsDressing()) return;
            Province province = Province.at(level, guard.blockPosition());
            if (guard.getCivilization() == null && province != null) guard.setCivilization(province.civilization);
            guard.equipGuard();
            guard.setHome(guard.blockPosition());
        } else if (event.getEntity() instanceof LordEntity) {
            LordEntity lord = (LordEntity) event.getEntity();
            if (!lord.getItemBySlot(EquipmentSlotType.HEAD).isEmpty()) return;
            Province province = Province.at(level, lord.blockPosition());
            if (lord.getCivilization() == null && province != null) lord.setCivilization(province.civilization);
            lord.equipRoyal();
            lord.setHome(lord.blockPosition());
        } else if (event.getEntity() instanceof ShopkeeperEntity) {
            ShopkeeperEntity keeper = (ShopkeeperEntity) event.getEntity();
            if (keeper.getCivilization() != null) return;
            Province province = Province.at(level, keeper.blockPosition());
            if (province != null) keeper.setCivilization(province.civilization);
        }
    }

    private static ITextComponent message(ServerPlayerEntity player, Province province, boolean entering) {
        int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
        String tone = rep >= 10 ? "friendly" : rep <= -10 ? "hostile" : "neutral";
        String action = entering ? "entering" : "leaving";
        return new net.minecraft.util.text.TranslationTextComponent("civilization." + action + "." + tone, province.name, province.civilization.displayName());
    }

    private static void maybeSentry(ServerPlayerEntity player, Province province) {
        int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
        if (rep > -10 || player.getRandom().nextInt(4) != 0) return;
        SentryEntity sentry = WorldGen.spawn((ServerWorld) player.level, ModEntities.SENTRY.get(), player.blockPosition().offset(6, 0, 6), province.civilization);
        if (sentry != null) sentry.equipGuard();
    }

    private static void wild(ServerPlayerEntity player) {
        if (!player.level.dimension().equals(World.OVERWORLD)) return;
        ServerWorld level = (ServerWorld) player.level;
        if (player.getRandom().nextInt(30) != 0) return;
        BlockPos pos = player.blockPosition().offset(player.getRandom().nextInt(24) - 12, 0, player.getRandom().nextInt(24) - 12);
        if (level.isNight() && level.getEntitiesOfClass(net.torocraft.toroquest.entity.VampireBatEntity.class, player.getBoundingBox().inflate(32)).size() < 3) {
            WorldGen.spawn(level, ModEntities.VAMPIRE_BAT.get(), WorldGen.surface(level, pos).above(2), null);
        } else if (!level.isNight() && player.getRandom().nextInt(4) == 0) {
            WorldGen.spawn(level, ModEntities.TORO.get(), WorldGen.surface(level, pos), null);
        }
    }

    @SubscribeEvent
    public void target(LivingSetAttackTargetEvent event) {
        if (!(event.getTarget() instanceof ToroEntity) || !((ToroEntity) event.getTarget()).isTame()) return;
        if (event.getEntity() instanceof net.minecraft.entity.passive.IronGolemEntity) {
            ((net.minecraft.entity.passive.IronGolemEntity) event.getEntity()).setTarget(null);
        }
    }

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) { ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            PlayerCiv.sync(player);
        }
    }

    @SubscribeEvent
    public void death(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayerEntity)) return; ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getEntity();
        QuestLogic.onKill(player, event.getEntityLiving());
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof PlayerEntity && ((PlayerEntity) event.getSource().getEntity()).getMainHandItem().getItem() == ModItems.SWORD_OF_PAIN.get()) { PlayerEntity player = (PlayerEntity) event.getSource().getEntity();
            float amount = event.getAmount();
            event.setAmount(amount * 2f);
            player.hurt(event.getSource(), amount / 2f);
        }
        LivingEntity living = event.getEntityLiving();
        {
            float reduction = 0;
            for (ItemStack stack : living.getArmorSlots()) {
                if (ModItems.isReinforced(stack) && (event.getSource().isProjectile() || event.getSource().isExplosion())) {
                    reduction += 0.2f;
                }
            }
            if (reduction > 0) {
                event.setAmount(event.getAmount() * Math.max(0.1f, 1f - reduction));
            }
        }
    }

    @SubscribeEvent
    public void place(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayerEntity) { ServerPlayerEntity player = (ServerPlayerEntity) event.getEntity();
            QuestLogic.onPlant(player, event.getPlacedBlock().getBlock());
        }
    }

    @SubscribeEvent
    public void broke(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return; ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        BlockState state = event.getState();
        QuestLogic.onBreak(player, event.getPos(), state.getBlock());
        if (player.getMainHandItem().getItem() != ModItems.PICKAXE_OF_GREED.get() || player.isCreative()) return;
        if (!player.hasCorrectToolForDrops(state)) return;
        event.setCanceled(true);
        World level = player.level;
        level.destroyBlock(event.getPos(), false, player);
        player.getMainHandItem().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(net.minecraft.util.Hand.MAIN_HAND));
        ItemStack drop;
        int roll = player.getRandom().nextInt(77);
        if (roll == 0) {
            drop = new ItemStack(state.getBlock().asItem(), state.getBlock().asItem().getDefaultInstance().getMaxStackSize());
            Advancements.grant(player, "jackpot");
            player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.jackpot"), false);
        } else if (player.getRandom().nextInt(10) == 0) {
            drop = new ItemStack(state.getBlock().asItem(), 4 + player.getRandom().nextInt(4));
        } else {
            drop = new ItemStack(Items.COAL, 1);
        }
        if (!drop.isEmpty() && drop.getItem() != Items.AIR) {
            net.minecraft.entity.item.ItemEntity entity = new net.minecraft.entity.item.ItemEntity(level, event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, drop);
            level.addFreshEntity(entity);
        }
    }

    @SubscribeEvent
    public void cured(LivingConversionEvent.Post event) {
        ShopkeeperEntity.restore((net.minecraft.entity.LivingEntity) event.getEntity(), event.getOutcome());
    }

    @SubscribeEvent
    public void breed(BabyEntitySpawnEvent event) {
        if (event.getParentA().getClass() == CowEntity.class && event.getParentB().getClass() == CowEntity.class) {
            event.setCanceled(true);
            return;
        }
        if (!Config.animalsAffectRep()) return;
        if (event.getCausedByPlayer() instanceof ServerPlayerEntity && event.getParentA() instanceof AnimalEntity) { ServerPlayerEntity player = (ServerPlayerEntity) event.getCausedByPlayer();
            Province province = Province.at((ServerWorld) player.level, event.getParentA().blockPosition());
            if (province != null) {
                PlayerCiv.get(player).ifPresent(civ -> {
                    civ.adjust(province.civilization, 1);
                    PlayerCiv.sync(player);
                });
            }
        }
    }

    private static final class Pending {
        final net.minecraft.util.RegistryKey<World> dimension;
        final int chunkX;
        final int chunkZ;
        Pending(net.minecraft.util.RegistryKey<World> dimension, int chunkX, int chunkZ) {
            this.dimension = dimension;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
        }
    }
}
