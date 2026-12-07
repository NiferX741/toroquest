package net.torocraft.toroquest.menu;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.torocraft.toroquest.ModMenus;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.quest.QuestLogic;
import org.jetbrains.annotations.Nullable;

public class LordMenu extends AbstractContainerMenu {
    private final Player player;
    @Nullable private final LordEntity lord;
    private final SimpleContainer donation = new SimpleContainer(9);

    public LordMenu(int id, Inventory inventory, @Nullable LordEntity lord) {
        super(ModMenus.LORD.get(), id);
        this.player = inventory.player;
        this.lord = lord;
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(donation, col, 8 + col * 18, 108));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 198));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return lord == null || (lord.isAlive() && lord.distanceToSqr(player) < 64);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 9) {
                if (!moveItemStackTo(stack, 9, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) return false;
        boolean ok = switch (id) {
            case 0 -> QuestLogic.accept(serverPlayer);
            case 1 -> QuestLogic.complete(serverPlayer);
            case 2 -> QuestLogic.abandon(serverPlayer);
            case 3 -> {
                QuestLogic.donate(serverPlayer, donation);
                yield true;
            }
            default -> false;
        };
        return ok;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            this.clearContainer(player, donation);
        }
    }
}
