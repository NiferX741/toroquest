package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class MonolithEyeEntity extends CivNpc {
    public MonolithEyeEntity(EntityType<? extends MonolithEyeEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(120, 6, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void travel(Vec3 travel) {
        LivingEntity target = getTarget();
        Vec3 desired = target == null
                ? new Vec3(0, Math.sin(tickCount * 0.08) * 0.04, 0)
                : target.getEyePosition().add(0, 3, 0).subtract(position()).normalize().scale(0.22);
        setDeltaMovement(desired);
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(120 * Config.bossHealth());
            setHealth(getMaxHealth());
        }
        LivingEntity target = getTarget();
        if (!level().isClientSide() && target != null && tickCount % 50 == 0) {
            Vec3 aim = target.getEyePosition().subtract(getEyePosition()).normalize();
            LargeFireball ball = new LargeFireball(level(), this, aim, 1);
            ball.setPos(getX(), getEyeY(), getZ());
            level().addFreshEntity(ball);
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(level, new ItemStack(Items.OBSIDIAN, 2 + random.nextInt(3)));
        if (random.nextFloat() < 0.2f) {
            spawnAtLocation(level, new ItemStack(ModItems.OBSIDIAN_SWORD.get()));
        }
    }
}
