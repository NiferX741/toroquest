package net.torocraft.toroquest.client;

import com.mojang.blaze3d.vertex.PoseStack;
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
        addRenderableWidget(new Button(leftPos + 8, topPos + 78, 52, 18, new net.minecraft.network.chat.TranslatableComponent("quest.gui.button.accept"), b -> click(0)));
        addRenderableWidget(new Button(leftPos + 62, topPos + 78, 52, 18, new net.minecraft.network.chat.TranslatableComponent("quest.gui.button.complete"), b -> click(1)));
        addRenderableWidget(new Button(leftPos + 116, topPos + 78, 52, 18, new net.minecraft.network.chat.TranslatableComponent("quest.gui.button.reject"), b -> click(2)));
        addRenderableWidget(new Button(leftPos + 116, topPos + 100, 52, 16, new net.minecraft.network.chat.TranslatableComponent("quest.gui.button.donate"), b -> click(3)));
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(PoseStack pose, float partial, int mouseX, int mouseY) {
        fill(pose, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF3B2A1A);
        fill(pose, leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + 76, 0xFF1A120C);
        fill(pose, leftPos + 6, topPos + 106, leftPos + 170, topPos + 126, 0xFF2A2118);
    }

    @Override
    protected void renderLabels(PoseStack pose, int mouseX, int mouseY) {
        font.draw(pose, title, 8, 6, 0xFFE7C27A);
        List<Component> lines = lines();
        int y = 18;
        for (Component line : lines) {
            font.draw(pose, line, 8, y, 0xFFE8E0D0);
            y += 10;
            if (y > 70) break;
        }
    }

    private List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        if (ClientCivState.civ() != null) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent("toroquest.screen.rep", ClientCivState.rep, ClientCivState.level().displayName()));
        }
        if (ClientCivState.hasQuest) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent(QuestIds.lang(ClientCivState.questType) + ".title"));
            lines.add(new net.minecraft.network.chat.TranslatableComponent(QuestIds.lang(ClientCivState.questType) + ".description",
                    ClientCivState.questNeed, name(ClientCivState.questItem), ClientCivState.questHint, ClientCivState.questRep, ClientCivState.questProg));
            lines.add(new net.minecraft.network.chat.TranslatableComponent("toroquest.screen.progress", ClientCivState.questProg, ClientCivState.questNeed));
        } else if (ClientCivState.hasOffer) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent(QuestIds.lang(ClientCivState.offerType) + ".title"));
            lines.add(new net.minecraft.network.chat.TranslatableComponent(QuestIds.lang(ClientCivState.offerType) + ".description",
                    ClientCivState.offerCount, name(ClientCivState.offerItem), ClientCivState.offerHint, ClientCivState.offerRep, 0));
        } else {
            lines.add(new net.minecraft.network.chat.TranslatableComponent("toroquest.screen.none"));
        }
        return lines;
    }

    private static Component name(String id) {
        if (id == null || id.isEmpty()) return new net.minecraft.network.chat.TextComponent("");
        Item item = ForgeRegistries.ITEMS.getValue(net.minecraft.resources.ResourceLocation.tryParse(id));
        if (item != null && item != net.minecraft.world.item.Items.AIR) return item.getDescription();
        return new net.minecraft.network.chat.TextComponent(id);
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partial);
        renderTooltip(pose, mouseX, mouseY);
    }
}
