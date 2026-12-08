package net.torocraft.toroquest.entity;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShopkeeperEntity extends AbstractVillager implements CivMember {
    private static final EntityDataAccessor<Integer> CIV = SynchedEntityData.defineId(ShopkeeperEntity.class, EntityDataSerializers.INT);
    private final Map<UUID, int[]> cures = new HashMap<>();
    private boolean curesLoaded;
    private boolean converted;

    public ShopkeeperEntity(EntityType<? extends ShopkeeperEntity> type, Level level) {
        super(type, level);
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.5)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CIV, -1);
    }

    @Override
    public CivilizationType getCivilization() {
        return CivilizationType.byId(this.entityData.get(CIV));
    }

    @Override
    public void setCivilization(CivilizationType type) {
        this.entityData.set(CIV, type == null ? -1 : type.ordinal());
        if (type != null) {
            setCustomName(net.minecraft.network.chat.Component.translatable("entity.toroquest.named",
                    net.minecraft.network.chat.Component.translatable(type.langKey()),
                    net.minecraft.network.chat.Component.translatable("entity.toroquest.shopkeeper")));
            setCustomNameVisible(true);
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        Player player = getTradingPlayer();
        CivilizationType civ = getCivilization();
        ReputationLevel rep = player == null || civ == null ? ReputationLevel.DRIFTER : CivNpc.repOf(player, civ);
        this.offers = ShopTrades.build(level, civ, rep);
        if (player != null) {
            applyCustomerPrices(player);
        }
    }

    /** Same cut a cured villager gives that player: gossip score times the offer's price multiplier, then Hero of the Village. */
    private void applyCustomerPrices(Player player) {
        if (this.offers == null) {
            return;
        }
        int reputation = cureReputation(player.getUUID());
        boolean hero = player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE);
        int amplifier = hero ? player.getEffect(MobEffects.HERO_OF_THE_VILLAGE).getAmplifier() : 0;
        for (MerchantOffer offer : this.offers) {
            if (reputation != 0) {
                offer.addToSpecialPriceDiff(-Mth.floor(reputation * offer.getPriceMultiplier()));
            }
            if (hero) {
                double factor = 0.3D + 0.0625D * amplifier;
                int reduction = Math.max(1, (int) Math.floor(factor * offer.getBaseCostA().getCount()));
                offer.addToSpecialPriceDiff(-reduction);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isAlive() && !isBaby()) {
            if (!level().isClientSide()) {
                setTradingPlayer(player);
                updateTrades((ServerLevel) level());
                openTradingScreen(player, getDisplayName(), 1);
            }
            return level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AbstractVillager getBreedOffspring(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob mate) {
        return null;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Civ", this.entityData.get(CIV));
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(CIV, input.getIntOr("Civ", -1));
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel && becomeZombie((ServerLevel) this.level(), source.getEntity())) {
            return;
        }
        super.die(source);
    }

    /** Same rule as a villager: always on hard, half the time on normal, when a zombie lands the kill. */
    private boolean becomeZombie(ServerLevel world, Entity killer) {
        if (converted) {
            return true;
        }
        if (!(killer instanceof Zombie)) {
            return false;
        }
        Difficulty difficulty = world.getDifficulty();
        if (difficulty != Difficulty.NORMAL && difficulty != Difficulty.HARD) {
            return false;
        }
        if (!net.minecraftforge.event.ForgeEventFactory.canLivingConvert(this, EntityTypes.ZOMBIE_VILLAGER, time -> {})) {
            return false;
        }
        if (difficulty != Difficulty.HARD && this.random.nextBoolean()) {
            return false;
        }
        ZombieVillager zombie = this.convertTo(EntityTypes.ZOMBIE_VILLAGER, ConversionParams.single(this, true, true), convertedZombie -> {
            convertedZombie.finalizeSpawn(world, world.getCurrentDifficultyAt(convertedZombie.blockPosition()), EntitySpawnReason.CONVERSION, new Zombie.ZombieGroupData(false, true));
            Holder<VillagerType> type = world.registryAccess().lookupOrThrow(Registries.VILLAGER_TYPE).getOrThrow(VillagerType.byBiome(world.getBiome(this.blockPosition())));
            Holder<VillagerProfession> job = world.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION).getOrThrow(VillagerProfession.NONE);
            convertedZombie.setVillagerData(new VillagerData(type, job, 1));
            convertedZombie.setPersistenceRequired();
            CompoundTag data = convertedZombie.getPersistentData();
            data.putBoolean("ToroShopkeeper", true);
            data.putInt("ToroCiv", this.entityData.get(CIV));
            data.put("ToroCures", savedCures());
            if (this.offers != null) {
                convertedZombie.setTradeOffers(this.offers.copy());
            }
            net.minecraftforge.event.ForgeEventFactory.onLivingConvert(this, convertedZombie);
            if (!killer.isSilent()) {
                world.levelEvent(null, 1026, this.blockPosition(), 0);
            }
        });
        converted = zombie != null;
        return converted;
    }

    /**
     * Vanilla cure always spawns a villager, then posts a second conversion after the cure gossip and nausea.
     * That second call is the one that already has the discount, so the villager is swapped for this shopkeeper.
     */
    public static void restore(LivingEntity original, LivingEntity outcome) {
        if (!(original instanceof ZombieVillager zombie) || !(outcome instanceof Villager villager)) {
            return;
        }
        CompoundTag data = zombie.getPersistentData();
        if (!data.getBooleanOr("ToroShopkeeper", false) || data.getBooleanOr("ToroRestored", false) || !villager.hasEffect(MobEffects.NAUSEA)) {
            return;
        }
        if (!(villager.level() instanceof ServerLevel world)) {
            return;
        }
        data.putBoolean("ToroRestored", true);
        ShopkeeperEntity shop = ModEntities.SHOPKEEPER.get().create(world, EntitySpawnReason.CONVERSION);
        if (shop == null) {
            return;
        }
        shop.copyPosition(villager);
        shop.setPersistenceRequired();
        CivilizationType type = CivilizationType.byId(data.getIntOr("ToroCiv", -1));
        if (type != null) {
            shop.setCivilization(type);
        }
        shop.loadCures(data.getListOrEmpty("ToroCures"));
        shop.absorbCure(villager);
        shop.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
        world.addFreshEntity(shop);
        villager.discard();
    }

    private void absorbCure(Villager villager) {
        for (Map.Entry<UUID, Object2IntMap<GossipType>> entry : villager.getGossips().getGossipEntries().entrySet()) {
            Object2IntMap<GossipType> values = entry.getValue();
            int major = values.getInt(GossipType.MAJOR_POSITIVE);
            int minor = values.getInt(GossipType.MINOR_POSITIVE);
            if (major != 0 || minor != 0) {
                addCure(entry.getKey(), major, minor);
            }
        }
    }

    private int cureReputation(UUID player) {
        ensureCures();
        int[] cur = cures.get(player);
        if (cur == null) {
            return 0;
        }
        return cur[0] * GossipType.MAJOR_POSITIVE.weight + cur[1] * GossipType.MINOR_POSITIVE.weight;
    }

    private void addCure(UUID player, int major, int minor) {
        ensureCures();
        addRaw(player, major, minor);
        writeCures();
    }

    private void addRaw(UUID player, int major, int minor) {
        int[] cur = cures.computeIfAbsent(player, id -> new int[2]);
        cur[0] = Math.min(GossipType.MAJOR_POSITIVE.max, cur[0] + major);
        cur[1] = Math.min(GossipType.MINOR_POSITIVE.max, cur[1] + minor);
    }

    private void ensureCures() {
        if (curesLoaded) {
            return;
        }
        curesLoaded = true;
        loadInto(getPersistentData().getListOrEmpty("ToroCures"));
    }

    private void loadCures(ListTag list) {
        curesLoaded = true;
        loadInto(list);
        writeCures();
    }

    private void loadInto(ListTag list) {
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompoundOrEmpty(i);
            long most = tag.getLongOr("Most", 0L);
            long least = tag.getLongOr("Least", 0L);
            if (most == 0L && least == 0L) {
                continue;
            }
            addRaw(new UUID(most, least), tag.getIntOr("Major", 0), tag.getIntOr("Minor", 0));
        }
    }

    private void writeCures() {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, int[]> entry : cures.entrySet()) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("Most", entry.getKey().getMostSignificantBits());
            tag.putLong("Least", entry.getKey().getLeastSignificantBits());
            tag.putInt("Major", entry.getValue()[0]);
            tag.putInt("Minor", entry.getValue()[1]);
            list.add(list.size(), tag);
        }
        getPersistentData().put("ToroCures", list);
    }

    private ListTag savedCures() {
        ensureCures();
        writeCures();
        ListTag stored = getPersistentData().getListOrEmpty("ToroCures");
        ListTag copy = new ListTag();
        for (int i = 0; i < stored.size(); i++) {
            copy.add(copy.size(), stored.getCompoundOrEmpty(i).copy());
        }
        return copy;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }
}
