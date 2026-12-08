package net.torocraft.toroquest.entity;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.ReputationLevel;
import javax.annotation.Nullable;

public class CivNpc extends CreatureEntity implements CivMember {
    private static final DataParameter<Integer> CIV = EntityDataManager.defineId(CivNpc.class, DataSerializers.INT);
    private static final DataParameter<Boolean> CAMP = EntityDataManager.defineId(CivNpc.class, DataSerializers.BOOLEAN);
    @Nullable protected BlockPos home;

    @SuppressWarnings("unchecked")
    protected CivNpc(EntityType<?> type, World level) {
        super((EntityType<? extends CreatureEntity>) type, level);
    }

    public static AttributeModifierMap.MutableAttribute npcAttributes(double health, double damage, double speed) {
        return CreatureEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 2.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CIV, -1);
        this.entityData.define(CAMP, false);
    }

    @Override
    public CivilizationType getCivilization() {
        return CivilizationType.byId(this.entityData.get(CIV));
    }

    @Override
    public void setCivilization(CivilizationType type) {
        this.entityData.set(CIV, type == null ? -1 : type.ordinal());
        refreshName();
    }

    public boolean isEncampment() {
        return this.entityData.get(CAMP);
    }

    public void setEncampment(boolean value) {
        this.entityData.set(CAMP, value);
    }

    public void setHome(BlockPos pos) {
        this.home = pos.immutable();
    }

    protected void refreshName() {
        if (!Config.specificEntityNames()) {
            return;
        }
        CivilizationType civ = getCivilization();
        String role = getType().getDescriptionId();
        if (civ == null) {
            setCustomName(new net.minecraft.util.text.TranslationTextComponent(role));
        } else {
            setCustomName(new net.minecraft.util.text.TranslationTextComponent("entity.toroquest.named", new net.minecraft.util.text.TranslationTextComponent(civ.langKey()), new net.minecraft.util.text.TranslationTextComponent(role)));
        }
        setCustomNameVisible(true);
    }

    protected boolean isFoe(PlayerEntity player) {
        CivilizationType civ = getCivilization();
        if (civ == null) {
            return false;
        }
        if (ModEffects.royal(player)) {
            return false;
        }
        return PlayerCiv.get(player).map(data -> data.reputation(civ) < -100).orElse(false);
    }

    protected void addGuardGoals(boolean attackPlayers) {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, CreatureEntity.class, 8, true, false,
                mob -> mob instanceof MonsterEntity && !(mob instanceof CivMember)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, CivNpc.class, 10, true, false, mob -> {
            if (mob instanceof ToroEntity && ((ToroEntity) mob).isTame()) return false;
            if (!(mob instanceof CivMember) || mob == this) return false; CivMember member = (CivMember) mob;
            CivilizationType mine = getCivilization();
            CivilizationType theirs = member.getCivilization();
            return mine != null && theirs != null && mine != theirs;
        }));
        if (attackPlayers) {
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false, entity -> entity instanceof PlayerEntity && isFoe((PlayerEntity) entity)));
        }
    }

    /** Diamond sword and shield, no armor, so the cape and tunic stay visible. */
    public void equipGuard() {
        setItemSlot(EquipmentSlotType.HEAD, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.CHEST, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.LEGS, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.FEET, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        setItemSlot(EquipmentSlotType.OFFHAND, new ItemStack(Items.SHIELD));
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            setDropChance(slot, 0.02f);
        }
    }

    protected ItemStack dyedLeather(Item item) {
        ItemStack stack = new ItemStack(item);
        CivilizationType civ = getCivilization();
        if (civ != null) {
            stack.getOrCreateTagElement("display").putInt("color", civ.color);
        }
        return stack;
    }

    /** Naked, or still wearing the old shared iron-and-leather kit. */
    public boolean needsDressing() {
        boolean naked = getItemBySlot(EquipmentSlotType.HEAD).isEmpty() && getItemBySlot(EquipmentSlotType.MAINHAND).isEmpty();
        boolean shared = getItemBySlot(EquipmentSlotType.MAINHAND).getItem() == Items.IRON_SWORD
                && getItemBySlot(EquipmentSlotType.HEAD).getItem() == Items.IRON_HELMET
                && getItemBySlot(EquipmentSlotType.CHEST).getItem() == Items.LEATHER_CHESTPLATE
                && getItemBySlot(EquipmentSlotType.LEGS).isEmpty()
                && getItemBySlot(EquipmentSlotType.FEET).isEmpty()
                && getItemBySlot(EquipmentSlotType.OFFHAND).isEmpty();
        return naked || shared;
    }

    public void equipRoyal() {
        setItemSlot(EquipmentSlotType.HEAD, new ItemStack(ModItems.ROYAL_HELMET.get()));
        setItemSlot(EquipmentSlotType.CHEST, new ItemStack(ModItems.ROYAL_CHESTPLATE.get()));
        setItemSlot(EquipmentSlotType.LEGS, new ItemStack(ModItems.ROYAL_LEGGINGS.get()));
        setItemSlot(EquipmentSlotType.FEET, new ItemStack(ModItems.ROYAL_BOOTS.get()));
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            setDropChance(slot, 0.0f);
        }
    }

    @Override
    public void setTarget(net.minecraft.entity.LivingEntity target) {
        if (!(this instanceof ToroEntity) && target instanceof ToroEntity && ((ToroEntity) target).isTame()) {
            super.setTarget(null);
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this instanceof ToroEntity) && getTarget() instanceof ToroEntity && ((ToroEntity) getTarget()).isTame()) {
            setTarget(null);
        }
        if (!level.isClientSide && getTarget() instanceof PlayerEntity && !isFoe((PlayerEntity) getTarget()) && !(this instanceof RainbowGuardEntity) && !(this instanceof RainbowKingEntity)) {
            setTarget(null);
        }
        if (home != null && getTarget() == null && distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 28 * 28) {
            getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.8);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Civ", this.entityData.get(CIV));
        tag.putBoolean("Camp", isEncampment());
        if (home != null) {
            tag.putInt("HomeX", home.getX());
            tag.putInt("HomeY", home.getY());
            tag.putInt("HomeZ", home.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(CIV, tag.getInt("Civ"));
        setEncampment(tag.getBoolean("Camp"));
        if (tag.contains("HomeX")) {
            home = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        refreshName();
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        data = super.finalizeSpawn(level, difficulty, reason, data, tag);
        refreshName();
        return data;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    protected static ItemStack potion(net.minecraft.potion.Potion potion) {
        return PotionUtils.setPotion(new ItemStack(Items.POTION), potion == null ? Potions.WATER : potion);
    }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        return ActionResultType.PASS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    public static ReputationLevel repOf(PlayerEntity player, CivilizationType civ) {
        if (civ == null) return ReputationLevel.DRIFTER;
        return PlayerCiv.get(player).map(data -> data.level(civ)).orElse(ReputationLevel.DRIFTER);
    }
}
