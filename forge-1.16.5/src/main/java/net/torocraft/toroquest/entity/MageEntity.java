package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class MageEntity extends CivNpc implements IRangedAttackMob {
    public MageEntity(EntityType<? extends MageEntity> type, World level) {
        super(type, level);
        this.xpReward = 25;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(60, 4, 0.28);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 18f));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 12f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        double dx = target.getX() - getX();
        double dy = target.getY(0.5) - getY(0.6);
        double dz = target.getZ() - getZ();
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.001) len = 1;
        SmallFireballEntity ball = new SmallFireballEntity(level, this, dx / len, dy / len, dz / len);
        ball.setPos(getX(), getY(0.6), getZ());
        level.addFreshEntity(ball);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount == 1) {
            getAttribute(net.minecraft.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(60 * Config.bossHealth());
            setHealth(getMaxHealth());
            setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new ItemStack(Items.BLAZE_ROD));
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(Items.BLAZE_ROD, 1 + random.nextInt(2)));
        if (random.nextFloat() < 0.15f) {
            spawnAtLocation(new ItemStack(ModItems.FIRE_SWORD.get()));
        }
    }
}
