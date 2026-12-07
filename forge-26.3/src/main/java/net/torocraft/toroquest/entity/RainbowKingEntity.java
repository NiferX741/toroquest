package net.torocraft.toroquest.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.torocraft.toroquest.Config;

public class RainbowKingEntity extends GuardEntity {
    public RainbowKingEntity(EntityType<? extends RainbowKingEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(180, 10, 0.28);
    }

    @Override
    protected boolean isFoe(Player player) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount % 80 == 0) {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        }
        if (!level().isClientSide() && tickCount == 1) {
            float health = Config.bossHealth();
            float damage = Config.bossDamage();
            getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(180 * health);
            setHealth(getMaxHealth());
            getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(10 * damage);
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_SWORD));
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.torocraft.toroquest.ModItems.ROYAL_HELMET.get()));
        }
    }
}
