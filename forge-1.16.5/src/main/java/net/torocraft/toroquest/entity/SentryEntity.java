package net.torocraft.toroquest.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.torocraft.toroquest.ModEffects;
import net.torocraft.toroquest.civilization.PlayerCiv;

public class SentryEntity extends GuardEntity {
    public SentryEntity(EntityType<? extends SentryEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(28, 6, 0.28);
    }

    /** Iron sword and dyed leather. The hooded face stays uncovered. */
    @Override
    public void equipGuard() {
        setItemSlot(EquipmentSlotType.HEAD, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.OFFHAND, ItemStack.EMPTY);
        setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(Items.IRON_SWORD));
        setItemSlot(EquipmentSlotType.CHEST, dyedLeather(Items.LEATHER_CHESTPLATE));
        setItemSlot(EquipmentSlotType.LEGS, dyedLeather(Items.LEATHER_LEGGINGS));
        setItemSlot(EquipmentSlotType.FEET, dyedLeather(Items.LEATHER_BOOTS));
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            setDropChance(slot, 0.02f);
        }
    }

    @Override
    protected boolean isFoe(PlayerEntity player) {
        if (getCivilization() == null || ModEffects.royal(player)) {
            return false;
        }
        return PlayerCiv.get(player).map(data -> data.reputation(getCivilization()) <= -10).orElse(false);
    }
}
