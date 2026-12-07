package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class ToroEntity extends CivNpc {
    private int charge;

    public ToroEntity(EntityType<? extends ToroEntity> type, World level) {
        super(type, level);
        this.xpReward = 20;
    }

    public boolean isCharging() {
        return charge > 0;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(80, 8, 0.28);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(80 * Config.toroHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8 * Config.toroDamage());
            setHealth(getMaxHealth());
        }
        if (charge > 0) charge--;
        LivingEntity target = getTarget();
        if (!level.isClientSide && target != null && tickCount % 50 == 0 && distanceToSqr(target) < 18 * 18) {
            Vector3d motion = target.position().subtract(position()).normalize().scale(1.3).add(0, 0.25, 0);
            setDeltaMovement(motion);
            charge = 12;
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity && isCharging()) { LivingEntity living = (LivingEntity) target;
            living.knockback(1.2F, getX() - living.getX(), getZ() - living.getZ());
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(ModItems.TORO_LEATHER.get(), 1 + random.nextInt(3 + looting)));
    }
}
