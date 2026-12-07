package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class MonolithEyeEntity extends CivNpc {
    public MonolithEyeEntity(EntityType<? extends MonolithEyeEntity> type, World level) {
        super(type, level);
        setNoGravity(true);
        this.xpReward = 40;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(120, 6, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.entity.ai.goal.HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new net.minecraft.entity.ai.goal.NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void travel(Vector3d travel) {
        LivingEntity target = getTarget();
        Vector3d desired = target == null
                ? new Vector3d(0, Math.sin(tickCount * 0.08) * 0.04, 0)
                : target.getEyePosition(1.0F).add(0, 3, 0).subtract(position()).normalize().scale(0.22);
        setDeltaMovement(desired);
        move(net.minecraft.entity.MoverType.SELF, getDeltaMovement());
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(120 * Config.bossHealth());
            setHealth(getMaxHealth());
        }
        LivingEntity target = getTarget();
        if (!level.isClientSide && target != null && tickCount % 50 == 0) {
            Vector3d aim = target.getEyePosition(1.0F).subtract(getEyePosition(1.0F)).normalize();
            FireballEntity ball = new FireballEntity(level, this, aim.x, aim.y, aim.z);
            ball.explosionPower = 1;
            ball.setPos(getX(), getEyeY(), getZ());
            level.addFreshEntity(ball);
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(Items.OBSIDIAN, 2 + random.nextInt(3)));
        if (random.nextFloat() < 0.2f) {
            spawnAtLocation(new ItemStack(ModItems.OBSIDIAN_SWORD.get()));
        }
    }
}
