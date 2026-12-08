package net.torocraft.toroquest;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import net.minecraftforge.server.ServerLifecycleHooks;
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
        if (!(event.getWorld() instanceof ServerLevel level)) return;
        if (!level.dimension().equals(Level.OVERWORLD)) return;
        int chunkX = event.getChunk().getPos().x;
        int chunkZ = event.getChunk().getPos().z;
        boolean fresh = event.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk && chunk.getInhabitedTime() == 0;
        if (fresh) {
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
            ServerLevel level = server.getLevel(pending.dimension());
            if (level == null) continue;
            work(level, pending.chunkX(), pending.chunkZ());
        }
    }

    private void work(ServerLevel level, int chunkX, int chunkZ) {
        CivWorldData data = CivWorldData.get(level);
        if (chunkX < 4 && chunkZ < 4) return;
        if (level.random.nextInt(Config.structureSpawnChance()) != 0) return;
        String type = STRUCTURES[level.random.nextInt(STRUCTURES.length)];
        if (!data.tryPlaceStructure(type, chunkX, chunkZ)) return;
        BlockPos pos = new BlockPos(chunkX * 16 + level.random.nextInt(16), 0, chunkZ * 16 + level.random.nextInt(16));
        if (WorldGen.dry(level, pos)) {
            WorldGen.special(level, pos, type);
        }
    }

    /** Houses placed by the village itself spawn without gear. Dress them once, from the province they stand in. */
    @SubscribeEvent
    public void join(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide() || !(event.getWorld() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof GuardEntity guard && !(guard instanceof BasEntity)) {
            if (!guard.needsDressing()) return;
            Province province = Province.at(level, guard.blockPosition());
            if (guard.getCivilization() == null && province != null) guard.setCivilization(province.civilization);
            guard.equipGuard();
            guard.setHome(guard.blockPosition());
        } else if (event.getEntity() instanceof LordEntity lord) {
            if (!lord.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) return;
            Province province = Province.at(level, lord.blockPosition());
            if (lord.getCivilization() == null && province != null) lord.setCivilization(province.civilization);
            lord.equipRoyal();
            lord.setHome(lord.blockPosition());
        } else if (event.getEntity() instanceof ShopkeeperEntity keeper) {
            if (keeper.getCivilization() != null) return;
            Province province = Province.at(level, keeper.blockPosition());
            if (province != null) keeper.setCivilization(province.civilization);
        }
    }

    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) return;
        if (serverPlayer.tickCount % 20 != 0) return;
        ModItems.tickReinforced(serverPlayer);
        QuestLogic.noteExplore(serverPlayer);
        Province province = Province.at(((net.minecraft.server.level.ServerLevel) serverPlayer.level), serverPlayer.blockPosition());
        PlayerCiv.get(serverPlayer).ifPresent(civ -> {
            int cellX = province == null ? Integer.MIN_VALUE : province.cellX;
            int cellZ = province == null ? Integer.MIN_VALUE : province.cellZ;
            boolean changed = cellX != civ.lastCellX || cellZ != civ.lastCellZ;
            if (!changed) return;
            if (civ.inside && civ.lastCellX != Integer.MIN_VALUE) {
                Province previous = Province.atChunk(((net.minecraft.server.level.ServerLevel) serverPlayer.level), civ.lastCellX * Config.provinceSizeChunks() + 1, civ.lastCellZ * Config.provinceSizeChunks() + 1);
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

    private static Component message(ServerPlayer player, Province province, boolean entering) {
        int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
        String tone = rep >= 10 ? "friendly" : rep <= -10 ? "hostile" : "neutral";
        String action = entering ? "entering" : "leaving";
        return new net.minecraft.network.chat.TranslatableComponent("civilization." + action + "." + tone, province.name, province.civilization.displayName());
    }

    private static void maybeSentry(ServerPlayer player, Province province) {
        int rep = PlayerCiv.get(player).map(civ -> civ.reputation(province.civilization)).orElse(0);
        if (rep > -10 || player.getRandom().nextInt(4) != 0) return;
        SentryEntity sentry = WorldGen.spawn(((net.minecraft.server.level.ServerLevel) player.level), ModEntities.SENTRY.get(), player.blockPosition().offset(6, 0, 6), province.civilization);
        if (sentry != null) sentry.equipGuard();
    }

    private static void wild(ServerPlayer player) {
        if (!player.level.dimension().equals(Level.OVERWORLD)) return;
        ServerLevel level = ((net.minecraft.server.level.ServerLevel) player.level);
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
        if (!(event.getTarget() instanceof ToroEntity toro) || !toro.isTame()) return;
        if (event.getEntity() instanceof net.minecraft.world.entity.animal.IronGolem golem) {
            golem.setTarget(null);
        }
    }

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            PlayerCiv.sync(player);
        }
    }

    @SubscribeEvent
    public void death(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        QuestLogic.onKill(player, event.getEntityLiving());
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player && player.getMainHandItem().is(ModItems.SWORD_OF_PAIN.get())) {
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
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestLogic.onPlant(player, event.getPlacedBlock().getBlock());
        }
    }

    @SubscribeEvent
    public void broke(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        BlockState state = event.getState();
        QuestLogic.onBreak(player, event.getPos(), state.getBlock());
        if (!player.getMainHandItem().is(ModItems.PICKAXE_OF_GREED.get()) || player.isCreative()) return;
        if (!player.hasCorrectToolForDrops(state)) return;
        event.setCanceled(true);
        Level level = player.level;
        level.destroyBlock(event.getPos(), false, player);
        player.getMainHandItem().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(net.minecraft.world.InteractionHand.MAIN_HAND));
        ItemStack drop;
        int roll = player.getRandom().nextInt(77);
        if (roll == 0) {
            drop = new ItemStack(state.getBlock().asItem(), state.getBlock().asItem().getDefaultInstance().getMaxStackSize());
            Advancements.grant(player, "jackpot");
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("toroquest.jackpot"), false);
        } else if (player.getRandom().nextInt(10) == 0) {
            drop = new ItemStack(state.getBlock().asItem(), 4 + player.getRandom().nextInt(4));
        } else {
            drop = new ItemStack(Items.COAL, 1);
        }
        if (!drop.isEmpty() && drop.getItem() != Items.AIR) {
            net.minecraft.world.entity.item.ItemEntity entity = new net.minecraft.world.entity.item.ItemEntity(level, event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, drop);
            level.addFreshEntity(entity);
        }
    }

    @SubscribeEvent
    public void cured(LivingConversionEvent.Post event) {
        ShopkeeperEntity.restore((net.minecraft.world.entity.LivingEntity) event.getEntity(), event.getOutcome());
    }

    @SubscribeEvent
    public void breed(BabyEntitySpawnEvent event) {
        if (event.getParentA().getClass() == Cow.class && event.getParentB().getClass() == Cow.class) {
            event.setCanceled(true);
            return;
        }
        if (!Config.animalsAffectRep()) return;
        if (event.getCausedByPlayer() instanceof ServerPlayer player && event.getParentA() instanceof Animal) {
            Province province = Province.at(((net.minecraft.server.level.ServerLevel) player.level), event.getParentA().blockPosition());
            if (province != null) {
                PlayerCiv.get(player).ifPresent(civ -> {
                    civ.adjust(province.civilization, 1);
                    PlayerCiv.sync(player);
                });
            }
        }
    }

    private record Pending(net.minecraft.resources.ResourceKey<Level> dimension, int chunkX, int chunkZ) {}
}
