package net.torocraft.toroquest.entity;

import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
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
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CIV, -1);
    }

    @Override
    public CivilizationType getCivilization() {
        return CivilizationType.byId(this.entityData.get(CIV));
    }

    @Override
    public void setCivilization(CivilizationType type) {
        this.entityData.set(CIV, type == null ? -1 : type.ordinal());
        if (type != null) {
            setCustomName(new net.minecraft.network.chat.TranslatableComponent("entity.toroquest.named",
                    new net.minecraft.network.chat.TranslatableComponent(type.langKey()),
                    new net.minecraft.network.chat.TranslatableComponent("entity.toroquest.shopkeeper")));
            setCustomNameVisible(true);
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
    }

    @Override
    protected void updateTrades() {
        Player player = getTradingPlayer();
        CivilizationType civ = getCivilization();
        ReputationLevel rep = player == null || civ == null ? ReputationLevel.DRIFTER : CivNpc.repOf(player, civ);
        MerchantOffers built = ShopTrades.build(civ, rep);
        this.offers = built;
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
            if (!level.isClientSide) {
                setTradingPlayer(player);
                updateTrades();
                openTradingScreen(player, getDisplayName(), 1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AbstractVillager getBreedOffspring(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob mate) {
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Civ", this.entityData.get(CIV));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(CIV, tag.getInt("Civ"));
    }

    @Override
    public void die(DamageSource source) {
        if (this.level instanceof ServerLevel && becomeZombie((ServerLevel) this.level, source.getEntity())) {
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
        if (!net.minecraftforge.event.ForgeEventFactory.canLivingConvert(this, EntityType.ZOMBIE_VILLAGER, time -> {})) {
            return false;
        }
        if (difficulty != Difficulty.HARD && this.random.nextBoolean()) {
            return false;
        }
        ZombieVillager zombie = (ZombieVillager) this.convertTo(EntityType.ZOMBIE_VILLAGER, false);
        if (zombie == null) {
            return false;
        }
        converted = true;
        zombie.finalizeSpawn(world, world.getCurrentDifficultyAt(zombie.blockPosition()), MobSpawnType.CONVERSION, new Zombie.ZombieGroupData(false, true), null);
        zombie.setVillagerData(new VillagerData(VillagerType.byBiome(world.getBiome(this.blockPosition())), VillagerProfession.NONE, 1));
        zombie.setPersistenceRequired();
        CompoundTag data = zombie.getPersistentData();
        data.putBoolean("ToroShopkeeper", true);
        data.putInt("ToroCiv", this.entityData.get(CIV));
        data.put("ToroCures", savedCures());
        if (this.offers != null) {
            zombie.setTradeOffers(this.offers.createTag());
        }
        net.minecraftforge.event.ForgeEventFactory.onLivingConvert(this, zombie);
        if (!killer.isSilent()) {
            world.levelEvent(null, 1026, this.blockPosition(), 0);
        }
        return true;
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
        if (!data.getBoolean("ToroShopkeeper") || data.getBoolean("ToroRestored") || !villager.hasEffect(MobEffects.CONFUSION)) {
            return;
        }
        if (!(villager.level instanceof ServerLevel world)) {
            return;
        }
        data.putBoolean("ToroRestored", true);
        ShopkeeperEntity shop = ModEntities.SHOPKEEPER.get().create(world);
        if (shop == null) {
            return;
        }
        shop.copyPosition(villager);
        shop.setPersistenceRequired();
        CivilizationType type = CivilizationType.byId(data.getInt("ToroCiv"));
        if (type != null) {
            shop.setCivilization(type);
        }
        shop.loadCures(data.getList("ToroCures", 10));
        shop.absorbCure(villager);
        shop.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
        world.addFreshEntity(shop);
        villager.discard();
    }

    private void absorbCure(Villager villager) {
        com.mojang.serialization.DynamicOps<Tag> ops = NbtOps.INSTANCE;
        Dynamic<Tag> stored = villager.getGossips().store(ops);
        Tag raw = stored.getValue();
        if (!(raw instanceof ListTag list)) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("Target")) {
                continue;
            }
            String type = entry.getString("Type");
            int value = entry.getInt("Value");
            if (GossipType.MAJOR_POSITIVE.id.equals(type)) {
                addCure(entry.getUUID("Target"), value, 0);
            } else if (GossipType.MINOR_POSITIVE.id.equals(type)) {
                addCure(entry.getUUID("Target"), 0, value);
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
        loadInto(getPersistentData().getList("ToroCures", 10));
    }

    private void loadCures(ListTag list) {
        curesLoaded = true;
        loadInto(list);
        writeCures();
    }

    private void loadInto(ListTag list) {
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            long most = tag.getLong("Most");
            long least = tag.getLong("Least");
            if (most == 0L && least == 0L) {
                continue;
            }
            addRaw(new UUID(most, least), tag.getInt("Major"), tag.getInt("Minor"));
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
            list.add(tag);
        }
        getPersistentData().put("ToroCures", list);
    }

    private ListTag savedCures() {
        ensureCures();
        writeCures();
        return getPersistentData().getList("ToroCures", 10).copy();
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
