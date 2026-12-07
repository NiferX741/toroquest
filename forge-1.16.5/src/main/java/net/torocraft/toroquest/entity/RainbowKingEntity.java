package net.torocraft.toroquest.entity;

import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.torocraft.toroquest.Config;

public class RainbowKingEntity extends GuardEntity {
    public RainbowKingEntity(EntityType<? extends RainbowKingEntity> type, World level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(180, 10, 0.28);
    }

    @Override
    protected boolean isFoe(PlayerEntity player) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount % 80 == 0) {
            addEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
        }
        if (!level.isClientSide && tickCount == 1) {
            float health = Config.bossHealth();
            float damage = Config.bossDamage();
            getAttribute(net.minecraft.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(180 * health);
            setHealth(getMaxHealth());
            getAttribute(net.minecraft.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(10 * damage);
            setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.GOLDEN_SWORD));
            setItemSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, new net.minecraft.item.ItemStack(net.torocraft.toroquest.ModItems.ROYAL_HELMET.get()));
        }
    }
}
