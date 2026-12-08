package net.torocraft.toroquest.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.ModItems;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.civilization.PlayerCiv;
import net.torocraft.toroquest.civilization.ReputationLevel;
import org.jetbrains.annotations.Nullable;

public class CivNpc extends PathfinderMob implements CivMember {
    private static final EntityDataAccessor<Integer> CIV = SynchedEntityData.defineId(CivNpc.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CAMP = SynchedEntityData.defineId(CivNpc.class, EntityDataSerializers.BOOLEAN);
    @Nullable protected BlockPos home;

    @SuppressWarnings("unchecked")
    protected CivNpc(EntityType<?> type, Level level) {
        super((EntityType<? extends PathfinderMob>) type, level);
    }

    public static AttributeSupplier.Builder npcAttributes(double health, double damage, double speed) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CIV, -1);
        builder.define(CAMP, false);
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
            setCustomName(Component.translatable(role));
        } else {
            setCustomName(Component.translatable("entity.toroquest.named", Component.translatable(civ.langKey()), Component.translatable(role)));
        }
        setCustomNameVisible(true);
    }

    protected boolean isFoe(Player player) {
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
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PathfinderMob.class, 8, true, false,
                (mob, level) -> mob instanceof Enemy && !(mob instanceof CivMember)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, CivNpc.class, 10, true, false, (mob, level) -> {
            if (mob instanceof ToroEntity toro && toro.isTame()) return false;
            if (!(mob instanceof CivMember member) || member == this) return false;
            CivilizationType mine = getCivilization();
            CivilizationType theirs = member.getCivilization();
            return mine != null && theirs != null && mine != theirs;
        }));
        if (attackPlayers) {
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (entity, level) -> entity instanceof Player player && isFoe(player)));
        }
    }

    /** Diamond sword and shield, no armor, so the tunic stays visible. */
    public void equipGuard() {
        setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setDropChance(slot, 0.02f);
        }
    }

    protected ItemStack dyedLeather(Item item) {
        ItemStack stack = new ItemStack(item);
        CivilizationType civ = getCivilization();
        if (civ != null) {
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(civ.color));
        }
        return stack;
    }

    /** Naked, or still wearing the old shared iron-and-leather kit. */
    public boolean needsDressing() {
        boolean naked = getItemBySlot(EquipmentSlot.HEAD).isEmpty() && getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
        boolean shared = getItemBySlot(EquipmentSlot.MAINHAND).getItem() == Items.IRON_SWORD
                && getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.IRON_HELMET
                && getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.LEATHER_CHESTPLATE
                && getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                && getItemBySlot(EquipmentSlot.FEET).isEmpty()
                && getItemBySlot(EquipmentSlot.OFFHAND).isEmpty();
        return naked || shared;
    }

    public void equipRoyal() {
        setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.ROYAL_HELMET.get()));
        setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ROYAL_CHESTPLATE.get()));
        setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.ROYAL_LEGGINGS.get()));
        setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.ROYAL_BOOTS.get()));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setDropChance(slot, 0.0f);
        }
    }

    @Override
    public void setTarget(net.minecraft.world.entity.LivingEntity target) {
        if (!(this instanceof ToroEntity) && target instanceof ToroEntity toro && toro.isTame()) {
            super.setTarget(null);
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this instanceof ToroEntity) && getTarget() instanceof ToroEntity toro && toro.isTame()) {
            setTarget(null);
        }
        if (!level().isClientSide() && getTarget() instanceof Player player && !isFoe(player) && !(this instanceof RainbowGuardEntity) && !(this instanceof RainbowKingEntity)) {
            setTarget(null);
        }
        if (home != null && getTarget() == null && distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 28 * 28) {
            getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.8);
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Civ", this.entityData.get(CIV));
        output.putBoolean("Camp", isEncampment());
        output.putBoolean("HasHome", home != null);
        if (home != null) {
            output.putInt("HomeX", home.getX());
            output.putInt("HomeY", home.getY());
            output.putInt("HomeZ", home.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(CIV, input.getIntOr("Civ", -1));
        setEncampment(input.getBooleanOr("Camp", false));
        if (input.getBooleanOr("HasHome", false)) {
            home = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        refreshName();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        refreshName();
        return data;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    protected static ItemStack potion(Holder<Potion> potion) {
        return PotionContents.createItemStack(Items.POTION, potion == null ? Potions.WATER : potion);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    public static ReputationLevel repOf(Player player, CivilizationType civ) {
        if (civ == null) return ReputationLevel.DRIFTER;
        return PlayerCiv.get(player).map(data -> data.level(civ)).orElse(ReputationLevel.DRIFTER);
    }
}
