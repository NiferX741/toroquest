package net.torocraft.toroquest.entity;

import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.torocraft.toroquest.Config;
import net.torocraft.toroquest.ModItems;

public class BasEntity extends GuardEntity {
    public BasEntity(EntityType<? extends BasEntity> type, World level) {
        super(type, level);
        this.xpReward = 80;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(250, 12, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.ARMOR, 10);
    }

    @Override
    protected boolean isFoe(net.minecraft.entity.player.PlayerEntity player) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount == 1) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(250 * Config.bossHealth());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12 * Config.bossDamage());
            setHealth(getMaxHealth());
            setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new ItemStack(ModItems.SWORD_OF_PAIN.get()));
            setItemSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            setDropChance(net.minecraft.inventory.EquipmentSlotType.MAINHAND, 0.35f);
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity) { LivingEntity living = (LivingEntity) target;
            living.addEffect(new EffectInstance(Effects.WITHER, 80, 0));
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (random.nextFloat() < 0.4f) {
            spawnAtLocation(new ItemStack(ModItems.SWORD_OF_PAIN.get()));
        }
        if (random.nextFloat() < 0.1f) {
            spawnAtLocation(new ItemStack(Items.NETHER_STAR));
        }
    }
}
