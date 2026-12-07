package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.ReputationLevel;
import org.jetbrains.annotations.Nullable;

public class ShopkeeperEntity extends AbstractVillager implements CivMember {
    private static final EntityDataAccessor<Integer> CIV = SynchedEntityData.defineId(ShopkeeperEntity.class, EntityDataSerializers.INT);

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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }
}
