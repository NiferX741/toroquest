package net.torocraft.toroquest.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.registries.ForgeRegistries;
import net.torocraft.toroquest.QuestIds;
import net.torocraft.toroquest.menu.LordMenu;
import net.torocraft.toroquest.network.ClientCivState;

public class LordScreen extends ContainerScreen<LordMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("toroquest", "textures/gui/lord_gui.png");
    private static final int TEXT = 4210752;

    private Button accept;
    private Button complete;
    private Button abandon;

    public LordScreen(LordMenu menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 239;
        this.titleLabelY = 5;
        this.inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        addButton(new Button(leftPos + 105, topPos + 15, 59, 20, new TranslationTextComponent("quest.gui.button.donate"), b -> click(3)));
        accept = addButton(new Button(leftPos + 105, topPos + 130, 59, 20, new TranslationTextComponent("quest.gui.button.accept"), b -> click(0)));
        complete = addButton(new Button(leftPos + 105, topPos + 130, 59, 20, new TranslationTextComponent("quest.gui.button.complete"), b -> click(1)));
        abandon = addButton(new Button(leftPos + 35, topPos + 130, 59, 20, new TranslationTextComponent("quest.gui.button.reject"), b -> click(2)));
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(MatrixStack pose, float partial, int mouseX, int mouseY) {
        if (minecraft == null) return;
        minecraft.getTextureManager().bind(TEXTURE);
        blit(pose, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(MatrixStack pose, int mouseX, int mouseY) {
        ITextComponent heading = ClientCivState.province == null || ClientCivState.province.isEmpty()
                ? title
                : new TranslationTextComponent("quest.gui.title", ClientCivState.province);
        font.draw(pose, heading, 5, 5, TEXT);
        font.draw(pose, new TranslationTextComponent("quest.gui.empty"), 18, 20, TEXT);
        ITextComponent questTitle = questTitle();
        if (questTitle != null) {
            font.draw(pose, questTitle, 7, 40, TEXT);
        }
        ITextComponent description = description();
        int y = 55;
        if (description != null) {
            for (IReorderingProcessor row : font.split(description, 115)) {
                if (y > 118) break;
                font.draw(pose, row, 30, y, TEXT);
                y += font.lineHeight;
            }
        }
        if (ClientCivState.hasQuest && y <= 118) {
            font.draw(pose, new TranslationTextComponent("toroquest.screen.progress", ClientCivState.questProg, ClientCivState.questNeed), 30, y, TEXT);
        }
    }

    private ITextComponent questTitle() {
        if (ClientCivState.hasQuest) return new TranslationTextComponent(QuestIds.lang(ClientCivState.questType) + ".title");
        if (ClientCivState.hasOffer) return new TranslationTextComponent(QuestIds.lang(ClientCivState.offerType) + ".title");
        return new TranslationTextComponent("toroquest.screen.none");
    }

    private ITextComponent description() {
        if (ClientCivState.hasQuest) {
            return new TranslationTextComponent(QuestIds.lang(ClientCivState.questType) + ".description",
                    ClientCivState.questNeed, name(ClientCivState.questItem), ClientCivState.questHint, ClientCivState.questRep, ClientCivState.questProg);
        }
        if (ClientCivState.hasOffer) {
            return new TranslationTextComponent(QuestIds.lang(ClientCivState.offerType) + ".description",
                    ClientCivState.offerCount, name(ClientCivState.offerItem), ClientCivState.offerHint, ClientCivState.offerRep, 0);
        }
        return null;
    }

    private static ITextComponent name(String id) {
        if (id == null || id.isEmpty() || !id.contains(":")) return new StringTextComponent(id == null ? "" : id);
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item != null && item != Items.AIR) return item.getName(new net.minecraft.item.ItemStack(item));
        return new StringTextComponent(id);
    }

    @Override
    public void render(MatrixStack pose, int mouseX, int mouseY, float partial) {
        boolean quest = ClientCivState.hasQuest;
        if (accept != null) accept.visible = !quest;
        if (complete != null) complete.visible = quest;
        if (abandon != null) abandon.visible = quest;
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partial);
        renderTooltip(pose, mouseX, mouseY);
    }
}
