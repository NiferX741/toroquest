package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.merchant.villager.VillagerTrades;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.MerchantOffer;
import net.minecraft.item.MerchantOffers;
import net.minecraft.world.World;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.world.server.ServerWorld;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.Province;
import net.torocraft.toroquest.civilization.ReputationLevel;
import javax.annotation.Nullable;

public class ShopkeeperEntity extends AbstractVillagerEntity implements CivMember {
    private static final DataParameter<Integer> CIV = EntityDataManager.defineId(ShopkeeperEntity.class, DataSerializers.INT);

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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }
}
