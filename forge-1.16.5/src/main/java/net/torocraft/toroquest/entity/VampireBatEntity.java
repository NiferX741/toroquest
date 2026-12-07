package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;

public class VampireBatEntity extends CivNpc {
    public VampireBatEntity(EntityType<? extends VampireBatEntity> type, World level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(12, 3, 0.35).add(Attributes.FLYING_SPEED, 0.4);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void travel(Vector3d travel) {
        if (isEffectiveAi() && getTarget() != null) {
            LivingEntity target = getTarget();
            Vector3d delta = target.getEyePosition(1.0F).subtract(position()).normalize().scale(0.18);
            setDeltaMovement(delta);
            move(net.minecraft.entity.MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(getDeltaMovement().add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
            move(net.minecraft.entity.MoverType.SELF, getDeltaMovement().scale(0.9));
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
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
