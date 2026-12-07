package net.torocraft.toroquest.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class BasEntity extends GuardEntity {
    public BasEntity(EntityType<? extends BasEntity> type, Level level) {
        super(type, level);
        this.xpReward = 80;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(250, 12, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.ARMOR, 10);
    }

    @Override
    protected boolean isFoe(net.minecraft.world.entity.player.Player player) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(250 * Config.bossHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12 * Config.bossDamage());
            setHealth(getMaxHealth());
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(ModItems.SWORD_OF_PAIN.get()));
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.35f);
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.world.damagesource.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (random.nextFloat() < 0.4f) {
            spawnAtLocation(new ItemStack(ModItems.SWORD_OF_PAIN.get()));
        }
        if (random.nextFloat() < 0.1f) {
            spawnAtLocation(new ItemStack(Items.NETHER_STAR));
        }
    }
}
