package net.torocraft.toroquest.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.torocraft.toroquest.ModMenus;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.quest.QuestLogic;
import javax.annotation.Nullable;

public class LordMenu extends Container {
    private final PlayerEntity player;
    @Nullable private final LordEntity lord;
    private final Inventory donation = new Inventory(1);

    public LordMenu(int id, PlayerInventory inventory, @Nullable LordEntity lord) {
        super(ModMenus.LORD.get(), id);
        this.player = inventory.player;
        this.lord = lord;
        addSlot(new Slot(donation, 0, 83, 17));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 157 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 215));
        }
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return lord == null || (lord.isAlive() && lord.distanceToSqr(player) < 64);
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index == 0) {
                if (!moveItemStackTo(stack, 1, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean clickMenuButton(PlayerEntity player, int id) {
        if (!(player instanceof net.minecraft.entity.player.ServerPlayerEntity)) return false;
        net.minecraft.entity.player.ServerPlayerEntity serverPlayer = (net.minecraft.entity.player.ServerPlayerEntity) player;
        if (id == 0) return QuestLogic.accept(serverPlayer);
        if (id == 1) return QuestLogic.complete(serverPlayer);
        if (id == 2) return QuestLogic.abandon(serverPlayer);
        if (id == 3) {
            QuestLogic.donate(serverPlayer, donation);
            return true;
        }
        return false;
    }

    @Override
    public void removed(PlayerEntity player) {
        super.removed(player);
        if (!player.level.isClientSide) {
            this.clearContainer(player, player.level, donation);
        }
    }
}
