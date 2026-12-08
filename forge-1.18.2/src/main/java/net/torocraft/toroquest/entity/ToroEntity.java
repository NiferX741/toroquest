package net.torocraft.toroquest.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModItems;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class ToroEntity extends CivNpc implements PlayerRideableJumping {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(ToroEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(ToroEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(ToroEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BABY = SynchedEntityData.defineId(ToroEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> ORDER = SynchedEntityData.defineId(ToroEntity.class, EntityDataSerializers.BYTE);
    private static final byte ORDER_FOLLOW = 0;
    private static final byte ORDER_STAY = 1;
    private static final byte ORDER_WANDER = 2;
    private static final int CHARGE_TIME = 12;
    private static final int CHARGE_COOLDOWN = 28;

    private int charge;
    private int age;
    private int inLove;
    private int chargeCooldown;
    private boolean mountedCharge;
    private final Set<Integer> chargeHits = new HashSet<>();

    public ToroEntity(EntityType<? extends ToroEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.maxUpStep = 1.0F;
    }

    public boolean isCharging() {
        return charge > 0 || this.entityData.get(CHARGING);
    }

    public boolean isTame() {
        return this.entityData.get(OWNER).isPresent();
    }

    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.entityData.set(SADDLED, saddled);
    }

    public byte getOrder() {
        return this.entityData.get(ORDER);
    }

    public void setOrder(byte order) {
        this.entityData.set(ORDER, order);
    }

    public boolean isOwnedBy(LivingEntity entity) {
        Optional<UUID> owner = this.entityData.get(OWNER);
        return entity != null && owner.isPresent() && owner.get().equals(entity.getUUID());
    }

    @Nullable
    public LivingEntity getOwner() {
        Optional<UUID> owner = this.entityData.get(OWNER);
        if (!owner.isPresent()) {
            return null;
        }
        Player player = this.level.getPlayerByUUID(owner.get());
        return player;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(80, 8, 0.30).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER, Optional.empty());
        this.entityData.define(CHARGING, false);
        this.entityData.define(SADDLED, false);
        this.entityData.define(BABY, false);
        this.entityData.define(ORDER, ORDER_FOLLOW);
    }

    @Override
    public boolean isBaby() {
        return this.entityData.get(BABY);
    }

    public void setBaby(boolean baby) {
        this.age = baby ? -24000 : 0;
        this.entityData.set(BABY, baby);
        refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (BABY.equals(key)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions size = super.getDimensions(pose);
        return isBaby() ? size.scale(0.5F) : size;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HoldStillGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(3, new BreedWithCowGoal(this));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6) {
            @Override
            public boolean canUse() {
                return ToroEntity.this.getOrder() == ORDER_WANDER && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return ToroEntity.this.getOrder() == ORDER_WANDER && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !ToroEntity.this.isBaby() && !ToroEntity.this.isTame() && super.canUse();
            }
        });
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(OWNER).ifPresent(id -> tag.putUUID("Owner", id));
        tag.putBoolean("Saddle", isSaddled());
        tag.putByte("Order", getOrder());
        tag.putInt("Age", this.age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
            setPersistenceRequired();
        }
        setSaddled(tag.getBoolean("Saddle"));
        setOrder(tag.getByte("Order"));
        this.age = tag.getInt("Age");
        boolean baby = this.age < 0;
        this.entityData.set(BABY, baby);
        if (baby) {
            refreshDimensions();
        }
    }

    private boolean sharesOwner(LivingEntity other) {
        if (!(other instanceof ToroEntity)) {
            return false;
        }
        Optional<UUID> mine = this.entityData.get(OWNER);
        Optional<UUID> theirs = ((ToroEntity) other).entityData.get(OWNER);
        return mine.isPresent() && theirs.isPresent() && mine.get().equals(theirs.get());
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (isBaby() || this.inLove > 0 || isOwnedBy(target) || sharesOwner(target)) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void aiStep() {
        LivingEntity kept = getTarget();
        super.aiStep();
        if (kept != null && kept.isAlive() && getTarget() == null && !isOwnedBy(kept) && !sharesOwner(kept)) {
            if (!isTame() || !(kept instanceof Player)) {
                setTarget(kept);
            } else if (kept != getControllingPassenger()) {
                setTarget(kept);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        tickBreeding();
        if (sharesOwner(getTarget())) {
            super.setTarget(null);
        }
        if (!level.isClientSide && tickCount == 1 && !isTame() && !isBaby()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(80 * Config.toroHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8 * Config.toroDamage());
            setHealth(getMaxHealth());
        }
        if (charge > 0) {
            charge--;
            if (!level.isClientSide && mountedCharge) {
                gore();
            }
            if (charge == 0) {
                mountedCharge = false;
                if (!level.isClientSide) {
                    this.entityData.set(CHARGING, false);
                }
            }
        } else if (chargeCooldown > 0) {
            chargeCooldown--;
        }
        if (isVehicle()) {
            getNavigation().stop();
            if (getTarget() != null) {
                setTarget(null);
            }
        }
        LivingEntity target = getTarget();
        if (!isBaby() && this.inLove <= 0 && !level.isClientSide && !isVehicle() && target != null && target != getOwner() && tickCount % 50 == 0 && distanceToSqr(target) < 18 * 18) {
            Vec3 motion = target.position().subtract(position()).normalize().scale(1.3).add(0, 0.25, 0);
            setDeltaMovement(motion);
            charge = CHARGE_TIME;
            this.entityData.set(CHARGING, true);
        }
    }

    private void gore() {
        float yaw = getYRot() * ((float) Math.PI / 180F);
        double lx = -Mth.sin(yaw);
        double lz = Mth.cos(yaw);
        AABB box = getBoundingBox().inflate(0.8, 0.3, 0.8).move(lx * 1.5, 0, lz * 1.5);
        float amount = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.6F;
        for (LivingEntity living : this.level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living == this || living == getControllingPassenger() || isOwnedBy(living) || sharesOwner(living) || !chargeHits.add(living.getId())) {
                continue;
            }
            if (living.hurt(DamageSource.mobAttack(this), amount)) {
                living.knockback(1.6F, getX() - living.getX(), getZ() - living.getZ());
            }
        }
    }

    public void tryMountedCharge() {
        if (charge > 0 || chargeCooldown > 0 || !isTame()) {
            return;
        }
        charge = CHARGE_TIME;
        chargeCooldown = CHARGE_COOLDOWN;
        mountedCharge = true;
        chargeHits.clear();
        this.entityData.set(CHARGING, true);
        if (!level.isClientSide) {
            playSound(SoundEvents.RAVAGER_ROAR, 0.9F, 0.75F);
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isAlive() && isVehicle() && canBeControlledByRider() && getControllingPassenger() instanceof LivingEntity) {
            LivingEntity rider = (LivingEntity) getControllingPassenger();
            setYRot(rider.getYRot());
            this.yRotO = getYRot();
            setXRot(rider.getXRot() * 0.5F);
            setRot(getYRot(), getXRot());
            this.yBodyRot = getYRot();
            this.yHeadRot = this.yBodyRot;
            float strafe = rider.xxa * 0.5F;
            float forward = rider.zza;
            if (forward <= 0.0F) {
                forward *= 0.25F;
            }
            boolean lunging = isVehicle() && isCharging();
            if (lunging) {
                forward = 1.0F;
            }
            if (isControlledByLocalInstance()) {
                float speed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
                if (lunging) {
                    speed *= 2.6F;
                }
                this.flyingSpeed = speed * 0.1F;
                setSpeed(speed);
                super.travel(new Vec3(strafe, travelVector.y, forward));
            } else {
                setDeltaMovement(Vec3.ZERO);
            }
            calculateEntityAnimation(this, false);
            return;
        }
        this.flyingSpeed = 0.02F;
        super.travel(travelVector);
    }

    @Override
    public boolean canBeControlledByRider() {
        return isTame() && isSaddled() && getControllingPassenger() instanceof Player && isOwnedBy((Player) getControllingPassenger());
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 2.15D;
    }

    @Override
    public void onPlayerJump(int power) {
        tryMountedCharge();
    }

    @Override
    public boolean canJump() {
        return isTame() && isSaddled();
    }

    @Override
    public void handleStartJump(int power) {
        tryMountedCharge();
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.WHEAT) {
            if (isBaby()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.age += (int) ((-this.age) * 0.1F);
                if (this.age >= 0) {
                    this.age = 0;
                    this.entityData.set(BABY, false);
                    refreshDimensions();
                }
                this.level.broadcastEntityEvent(this, (byte) 7);
                return InteractionResult.sidedSuccess(this.level.isClientSide);
            }
            if (this.age == 0) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                super.setTarget(null);
                this.inLove = 600;
                this.level.broadcastEntityEvent(this, (byte) 18);
                if (!isTame()) {
                    tryTame(player);
                }
                return InteractionResult.sidedSuccess(this.level.isClientSide);
            }
            if (!isTame()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                tryTame(player);
                return InteractionResult.sidedSuccess(this.level.isClientSide);
            }
            if (getHealth() < getMaxHealth()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                heal(8.0F);
                this.level.broadcastEntityEvent(this, (byte) 7);
                return InteractionResult.sidedSuccess(this.level.isClientSide);
            }
        }
        if (!isBaby() && isTame() && isOwnedBy(player) && stack.getItem() == Items.SADDLE && !isSaddled()) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            setSaddled(true);
            if (!this.level.isClientSide) {
                playSound(SoundEvents.HORSE_SADDLE, 0.5F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        if (isTame() && isOwnedBy(player) && player.isShiftKeyDown() && isSaddled() && stack.getItem() == Items.SADDLE) {
            setSaddled(false);
            if (!this.level.isClientSide) {
                player.addItem(new ItemStack(Items.SADDLE));
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        if (isTame() && player.isShiftKeyDown()) {
            if (!isOwnedBy(player)) {
                if (!this.level.isClientSide) {
                    player.displayClientMessage(new TextComponent("This toro obeys only its owner."), true);
                }
                return InteractionResult.FAIL;
            }
            if (!this.level.isClientSide) {
                cycleOrder(player);
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        if (!isBaby() && isTame() && isSaddled() && !player.isShiftKeyDown() && !isVehicle()) {
            if (!isOwnedBy(player)) {
                if (!this.level.isClientSide) {
                    player.displayClientMessage(new TextComponent("This toro obeys only its owner."), true);
                }
                return InteractionResult.FAIL;
            }
            if (!this.level.isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7 || id == 18) {
            burst(ParticleTypes.HEART);
        } else if (id == 6) {
            burst(ParticleTypes.SMOKE);
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void burst(SimpleParticleType type) {
        for (int i = 0; i < 7; i++) {
            double dx = this.random.nextGaussian() * 0.02;
            double dy = this.random.nextGaussian() * 0.02;
            double dz = this.random.nextGaussian() * 0.02;
            this.level.addParticle(type, getX() + this.random.nextFloat() * getBbWidth() * 2.0F - getBbWidth(), getY() + 0.5 + this.random.nextFloat() * getBbHeight(), getZ() + this.random.nextFloat() * getBbWidth() * 2.0F - getBbWidth(), dx, dy, dz);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity && sharesOwner((LivingEntity) attacker)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity && sharesOwner((LivingEntity) target)) {
            return false;
        }
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity && isCharging()) {
            LivingEntity living = (LivingEntity) target;
            living.knockback(1.2F, getX() - living.getX(), getZ() - living.getZ());
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(ModItems.TORO_LEATHER.get(), 1 + random.nextInt(3 + looting)));
        if (isSaddled()) {
            spawnAtLocation(new ItemStack(Items.SADDLE));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COW_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
    }

    private void cycleOrder(Player player) {
        byte next = (byte) ((getOrder() + 1) % 3);
        setOrder(next);
        getNavigation().stop();
        if (next == ORDER_STAY) {
            super.setTarget(null);
        }
        String text = "Toro will follow you.";
        if (next == ORDER_STAY) {
            text = "Toro will stay here.";
        } else if (next == ORDER_WANDER) {
            text = "Toro will wander.";
        }
        player.displayClientMessage(new TextComponent(text), true);
    }

    private static final class HoldStillGoal extends Goal {
        private final ToroEntity toro;

        private HoldStillGoal(ToroEntity toro) {
            this.toro = toro;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return toro.isTame() && toro.getOrder() == ORDER_STAY && !toro.isVehicle();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            toro.getNavigation().stop();
        }

        @Override
        public void tick() {
            toro.getNavigation().stop();
        }
    }

    private static final class FollowOwnerGoal extends Goal {
        private final ToroEntity toro;

        private FollowOwnerGoal(ToroEntity toro) {
            this.toro = toro;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = toro.getOwner();
            return owner != null && toro.isTame() && toro.getOrder() == ORDER_FOLLOW && toro.inLove <= 0 && !toro.isVehicle() && toro.getTarget() == null && toro.distanceToSqr(owner) > 100;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity owner = toro.getOwner();
            return owner != null && toro.getOrder() == ORDER_FOLLOW && toro.inLove <= 0 && !toro.isVehicle() && toro.getTarget() == null && toro.distanceToSqr(owner) > 16;
        }

        @Override
        public void tick() {
            LivingEntity owner = toro.getOwner();
            if (owner == null) {
                return;
            }
            toro.getLookControl().setLookAt(owner, 10.0F, toro.getMaxHeadXRot());
            toro.getNavigation().moveTo(owner, 1.15);
            if (toro.distanceToSqr(owner) > 32 * 32) {
                toro.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            }
        }
    }

    private void tryTame(Player player) {
        if (player.getAbilities().instabuild || this.random.nextInt(3) == 0) {
            this.entityData.set(OWNER, Optional.of(player.getUUID()));
            setPersistenceRequired();
            super.setTarget(null);
            this.level.broadcastEntityEvent(this, (byte) 7);
        } else {
            this.level.broadcastEntityEvent(this, (byte) 6);
        }
    }

    private void tickBreeding() {
        if (this.level.isClientSide) {
            return;
        }
        if (this.age < 0) {
            this.age++;
            if (this.age == 0) {
                this.entityData.set(BABY, false);
                refreshDimensions();
            }
        } else if (this.age > 0) {
            this.age--;
        }
        if (this.inLove > 0) {
            this.inLove--;
            if (this.inLove % 10 == 0 && this.level instanceof ServerLevel) {
                ((ServerLevel) this.level).sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() + 0.3D, getZ(), 1, 0.3D, 0.2D, 0.3D, 0.0D);
            }
        }
    }

    private static final class BreedWithCowGoal extends Goal {
        private final ToroEntity toro;
        private Cow cow;
        private int calm;

        private BreedWithCowGoal(ToroEntity toro) {
            this.toro = toro;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (toro.isBaby() || toro.inLove <= 0 || toro.isVehicle()) {
                return false;
            }
            this.cow = nearestCow();
            return this.cow != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.cow != null && this.cow.isAlive() && this.cow.isInLove() && toro.inLove > 0 && toro.distanceToSqr(this.cow) < 256;
        }

        @Override
        public void stop() {
            this.cow = null;
            this.calm = 0;
        }

        @Override
        public void tick() {
            if (this.cow == null) {
                return;
            }
            toro.getLookControl().setLookAt(this.cow, 10.0F, toro.getMaxHeadXRot());
            toro.getNavigation().moveTo(this.cow, 1.0D);
            if (toro.distanceToSqr(this.cow) < 9.0D) {
                this.calm++;
                if (this.calm >= 40) {
                    mate();
                }
            }
        }

        private Cow nearestCow() {
            Cow closest = null;
            double best = 65;
            for (Cow candidate : toro.level.getEntitiesOfClass(Cow.class, toro.getBoundingBox().inflate(8))) {
                if (candidate.getClass() != Cow.class || !candidate.isInLove() || !candidate.isAlive()) {
                    continue;
                }
                double distance = toro.distanceToSqr(candidate);
                if (distance < best) {
                    best = distance;
                    closest = candidate;
                }
            }
            return closest;
        }

        private void mate() {
            if (!(toro.level instanceof ServerLevel world)) {
                return;
            }
            Cow partner = this.cow;
            boolean toroBaby = toro.random.nextBoolean();
            ToroEntity bornToro = null;
            Cow bornCow = null;
            if (toroBaby) {
                bornToro = ModEntities.TORO.get().create(world);
                if (bornToro != null) {
                    bornToro.setBaby(true);
                    bornToro.moveTo(partner.getX(), partner.getY(), partner.getZ(), 0.0F, 0.0F);
                }
            } else {
                bornCow = EntityType.COW.create(world);
                if (bornCow != null) {
                    bornCow.setBaby(true);
                    bornCow.moveTo(partner.getX(), partner.getY(), partner.getZ(), 0.0F, 0.0F);
                }
            }
            BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(partner, toro, bornCow);
            boolean cancelled = MinecraftForge.EVENT_BUS.post(event);
            if (!cancelled) {
                Entity child = bornToro != null ? bornToro : event.getChild() != null ? event.getChild() : bornCow;
                if (child != null) {
                    world.addFreshEntity(child);
                }
                world.addFreshEntity(new ExperienceOrb(world, toro.getX(), toro.getY(), toro.getZ(), toro.random.nextInt(7) + 1));
                world.broadcastEntityEvent(toro, (byte) 18);
                world.broadcastEntityEvent(partner, (byte) 18);
            }
            toro.age = 6000;
            toro.inLove = 0;
            partner.setAge(6000);
            partner.resetLove();
            this.calm = 0;
            this.cow = null;
        }
    }
}
