package net.torocraft.toroquest.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.torocraft.toroquest.QuestIds;
import net.torocraft.toroquest.menu.LordMenu;
import net.torocraft.toroquest.network.ClientCivState;

import java.util.ArrayList;
import java.util.List;

public class LordScreen extends AbstractContainerScreen<LordMenu> {
    public LordScreen(LordMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.inventoryLabelY = 128;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("quest.gui.button.accept"), b -> click(0)).bounds(leftPos + 8, topPos + 78, 52, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("quest.gui.button.complete"), b -> click(1)).bounds(leftPos + 62, topPos + 78, 52, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("quest.gui.button.reject"), b -> click(2)).bounds(leftPos + 116, topPos + 78, 52, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("quest.gui.button.donate"), b -> click(3)).bounds(leftPos + 116, topPos + 100, 52, 16).build());
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF3B2A1A);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + 76, 0xFF1A120C);
        graphics.fill(leftPos + 6, topPos + 106, leftPos + 170, topPos + 126, 0xFF2A2118);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0xFFE7C27A, false);
        List<Component> lines = lines();
        int y = 18;
        for (Component line : lines) {
            graphics.drawString(font, line, 8, y, 0xFFE8E0D0, false);
            y += 10;
            if (y > 70) break;
        }
    }

    private List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        if (ClientCivState.civ() != null) {
            lines.add(Component.translatable("toroquest.screen.rep", ClientCivState.rep, ClientCivState.level().displayName()));
        }
        if (ClientCivState.hasQuest) {
            lines.add(Component.translatable(QuestIds.lang(ClientCivState.questType) + ".title"));
            lines.add(Component.translatable(QuestIds.lang(ClientCivState.questType) + ".description",
                    ClientCivState.questNeed, name(ClientCivState.questItem), ClientCivState.questHint, ClientCivState.questRep, ClientCivState.questProg));
            lines.add(Component.translatable("toroquest.screen.progress", ClientCivState.questProg, ClientCivState.questNeed));
        } else if (ClientCivState.hasOffer) {
            lines.add(Component.translatable(QuestIds.lang(ClientCivState.offerType) + ".title"));
            lines.add(Component.translatable(QuestIds.lang(ClientCivState.offerType) + ".description",
                    ClientCivState.offerCount, name(ClientCivState.offerItem), ClientCivState.offerHint, ClientCivState.offerRep, 0));
        } else {
            lines.add(Component.translatable("toroquest.screen.none"));
        }
        return lines;
    }

    private static Component name(String id) {
        if (id == null || id.isEmpty()) return Component.literal("");
        Item item = ForgeRegistries.ITEMS.getValue(net.minecraft.resources.ResourceLocation.tryParse(id));
        if (item != null && item != net.minecraft.world.item.Items.AIR) return item.getDescription();
        return Component.literal(id);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
