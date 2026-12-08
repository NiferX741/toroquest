package net.torocraft.toroquest.entity;

import com.mojang.serialization.Dynamic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerData;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerProfession;
import net.minecraft.entity.villager.VillagerType;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.ZombieVillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.MerchantOffer;
import net.minecraft.item.MerchantOffers;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTDynamicOps;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.village.GossipType;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.civilization.ReputationLevel;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShopkeeperEntity extends AbstractVillagerEntity implements CivMember {
    private static final DataParameter<Integer> CIV = EntityDataManager.defineId(ShopkeeperEntity.class, DataSerializers.INT);
    private final Map<UUID, int[]> cures = new HashMap<UUID, int[]>();
    private boolean curesLoaded;
    private boolean converted;

    public ShopkeeperEntity(EntityType<? extends ShopkeeperEntity> type, World level) {
        super(type, level);
    }

    public static net.minecraft.entity.ai.attributes.AttributeModifierMap.MutableAttribute createAttributes() {
        return net.minecraft.entity.MobEntity.createMobAttributes()
                .add(net.minecraft.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.5)
                .add(net.minecraft.entity.ai.attributes.Attributes.FOLLOW_RANGE, 32);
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
            setCustomName(new net.minecraft.util.text.TranslationTextComponent("entity.toroquest.named",
                    new net.minecraft.util.text.TranslationTextComponent(type.langKey()),
                    new net.minecraft.util.text.TranslationTextComponent("entity.toroquest.shopkeeper")));
            setCustomNameVisible(true);
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
    }

    @Override
    protected void updateTrades() {
        PlayerEntity player = getTradingPlayer();
        CivilizationType civ = resolveCiv();
        ReputationLevel rep = player == null ? ReputationLevel.DRIFTER : CivNpc.repOf(player, civ);
        this.offers = ShopTrades.build(civ, rep);
        if (player != null) {
            applyCustomerPrices(player);
        }
    }

    /** Same cut a cured villager gives that player: gossip score times the offer's price multiplier, then Hero of the Village. */
    private void applyCustomerPrices(PlayerEntity player) {
        if (this.offers == null) {
            return;
        }
        int reputation = cureReputation(player.getUUID());
        boolean hero = player.hasEffect(Effects.HERO_OF_THE_VILLAGE);
        int amplifier = hero ? player.getEffect(Effects.HERO_OF_THE_VILLAGE).getAmplifier() : 0;
        for (MerchantOffer offer : this.offers) {
            if (reputation != 0) {
                offer.addToSpecialPriceDiff(-MathHelper.floor(reputation * offer.getPriceMultiplier()));
            }
            if (hero) {
                double factor = 0.3D + 0.0625D * amplifier;
                int reduction = Math.max(1, (int) Math.floor(factor * offer.getBaseCostA().getCount()));
                offer.addToSpecialPriceDiff(-reduction);
            }
        }
    }

    /** Shopkeepers placed before civilization was stored still belong to the province they stand in. */
    private CivilizationType resolveCiv() {
        CivilizationType stored = getCivilization();
        if (stored != null) {
            return stored;
        }
        CivilizationType found = CivilizationType.EARTH;
        if (this.level instanceof ServerWorld) {
            Province province = Province.at((ServerWorld) this.level, this.blockPosition());
            if (province != null && province.civilization != null) {
                found = province.civilization;
            }
        }
        setCivilization(found);
        return found;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (isAlive() && !isBaby()) {
            if (!level.isClientSide) {
                CivilizationType civ = resolveCiv();
                ReputationLevel rep = CivNpc.repOf(player, civ);
                if (!rep.canTrade()) {
                    player.sendMessage(new net.minecraft.util.text.TranslationTextComponent("toroquest.shop.refused", rep.displayName()), player.getUUID());
                    return ActionResultType.CONSUME;
                }
                setTradingPlayer(player);
                updateTrades();
                openTradingScreen(player, getDisplayName(), 1);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AbstractVillagerEntity getBreedOffspring(net.minecraft.world.server.ServerWorld level, net.minecraft.entity.AgeableEntity mate) {
        return null;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Civ", this.entityData.get(CIV));
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(CIV, tag.getInt("Civ"));
    }

    @Override
    public void die(DamageSource source) {
        if (this.level instanceof ServerWorld && becomeZombie((ServerWorld) this.level, source.getEntity())) {
            return;
        }
        super.die(source);
    }

    /** Same rule as a villager: always on hard, half the time on normal, when a zombie lands the kill. */
    private boolean becomeZombie(ServerWorld world, Entity killer) {
        if (converted) {
            return true;
        }
        if (!(killer instanceof ZombieEntity)) {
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
        ZombieVillagerEntity zombie = (ZombieVillagerEntity) this.convertTo(EntityType.ZOMBIE_VILLAGER, false);
        if (zombie == null) {
            return false;
        }
        converted = true;
        zombie.finalizeSpawn(world, world.getCurrentDifficultyAt(zombie.blockPosition()), SpawnReason.CONVERSION, new ZombieEntity.GroupData(false, true), null);
        zombie.setVillagerData(new VillagerData(VillagerType.byBiome(world.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getResourceKey(world.getBiome(this.blockPosition()))), VillagerProfession.NONE, 1));
        zombie.setPersistenceRequired();
        CompoundNBT data = zombie.getPersistentData();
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
        if (!(original instanceof ZombieVillagerEntity) || !(outcome instanceof VillagerEntity)) {
            return;
        }
        ZombieVillagerEntity zombie = (ZombieVillagerEntity) original;
        VillagerEntity villager = (VillagerEntity) outcome;
        CompoundNBT data = zombie.getPersistentData();
        if (!data.getBoolean("ToroShopkeeper") || data.getBoolean("ToroRestored") || !villager.hasEffect(Effects.CONFUSION)) {
            return;
        }
        if (!(villager.level instanceof ServerWorld)) {
            return;
        }
        data.putBoolean("ToroRestored", true);
        ServerWorld world = (ServerWorld) villager.level;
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
        shop.addEffect(new EffectInstance(Effects.CONFUSION, 200));
        world.addFreshEntity(shop);
        villager.remove();
    }

    private void absorbCure(VillagerEntity villager) {
        Dynamic<INBT> stored = villager.getGossips().store(NBTDynamicOps.INSTANCE);
        INBT raw = stored.getValue();
        if (!(raw instanceof ListNBT)) {
            return;
        }
        ListNBT list = (ListNBT) raw;
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT entry = list.getCompound(i);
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
        int[] cur = cures.get(player);
        if (cur == null) {
            cur = new int[2];
            cures.put(player, cur);
        }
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

    private void loadCures(ListNBT list) {
        curesLoaded = true;
        loadInto(list);
        writeCures();
    }

    private void loadInto(ListNBT list) {
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT tag = list.getCompound(i);
            long most = tag.getLong("Most");
            long least = tag.getLong("Least");
            if (most == 0L && least == 0L) {
                continue;
            }
            addRaw(new UUID(most, least), tag.getInt("Major"), tag.getInt("Minor"));
        }
    }

    private void writeCures() {
        ListNBT list = new ListNBT();
        for (Map.Entry<UUID, int[]> entry : cures.entrySet()) {
            CompoundNBT tag = new CompoundNBT();
            tag.putLong("Most", entry.getKey().getMostSignificantBits());
            tag.putLong("Least", entry.getKey().getLeastSignificantBits());
            tag.putInt("Major", entry.getValue()[0]);
            tag.putInt("Minor", entry.getValue()[1]);
            list.add(tag);
        }
        getPersistentData().put("ToroCures", list);
    }

    private ListNBT savedCures() {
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
