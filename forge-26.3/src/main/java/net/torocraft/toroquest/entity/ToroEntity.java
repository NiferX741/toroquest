package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class ToroEntity extends CivNpc {
    private int charge;

    public ToroEntity(EntityType<? extends ToroEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public boolean isCharging() {
        return charge > 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(80, 8, 0.28);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(80 * Config.toroHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8 * Config.toroDamage());
            setHealth(getMaxHealth());
        }
        if (charge > 0) charge--;
        LivingEntity target = getTarget();
        if (!level().isClientSide() && target != null && tickCount % 50 == 0 && distanceToSqr(target) < 18 * 18) {
            Vec3 motion = target.position().subtract(position()).normalize().scale(1.3).add(0, 0.25, 0);
            setDeltaMovement(motion);
            charge = 12;
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living && isCharging()) {
            living.knockback(1.2, getX() - living.getX(), getZ() - living.getZ(), living.damageSources().mobAttack(this), 0.0F);
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(ModItems.TORO_LEATHER.get(), 1 + random.nextInt(3)));
    }
}
