package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class VampireBatEntity extends CivNpc {
    public VampireBatEntity(EntityType<? extends VampireBatEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(12, 3, 0.35).add(Attributes.FLYING_SPEED, 0.4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void travel(Vec3 travel) {
        if (isEffectiveAi() && getTarget() != null) {
            LivingEntity target = getTarget();
            Vec3 delta = target.getEyePosition().subtract(position()).normalize().scale(0.18);
            setDeltaMovement(delta);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(getDeltaMovement().add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement().scale(0.9));
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            heal(1.5f);
        }
        return hit;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }
}
