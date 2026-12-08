package net.torocraft.toroquest.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.civilization.PlayerCiv;

public class SentryEntity extends GuardEntity {
    public SentryEntity(EntityType<? extends SentryEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(28, 6, 0.28);
    }

    /** Iron sword and dyed leather. The hooded face stays uncovered. */
    @Override
    public void equipGuard() {
        setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        setItemSlot(EquipmentSlot.CHEST, dyedLeather(Items.LEATHER_CHESTPLATE));
        setItemSlot(EquipmentSlot.LEGS, dyedLeather(Items.LEATHER_LEGGINGS));
        setItemSlot(EquipmentSlot.FEET, dyedLeather(Items.LEATHER_BOOTS));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setDropChance(slot, 0.02f);
        }
    }

    @Override
    protected boolean isFoe(Player player) {
        if (getCivilization() == null || ModEffects.royal(player)) {
            return false;
        }
        return PlayerCiv.get(player).map(data -> data.reputation(getCivilization()) <= -10).orElse(false);
    }
}
