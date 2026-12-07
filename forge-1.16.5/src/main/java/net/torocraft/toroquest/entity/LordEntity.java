package net.torocraft.toroquest.entity;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.menu.LordMenu;
import net.torocraft.toroquest.quest.QuestLogic;
import javax.annotation.Nullable;

public class LordEntity extends CivNpc implements INamedContainerProvider {
    public LordEntity(EntityType<? extends LordEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return npcAttributes(40, 2, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.5));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount % 200 == 0) {
            equipRoyal();
        }
    }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (level.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        if (player instanceof net.minecraft.entity.player.ServerPlayerEntity) {
            net.minecraft.entity.player.ServerPlayerEntity serverPlayer = (net.minecraft.entity.player.ServerPlayerEntity) player;
            QuestLogic.prepareTalk(serverPlayer, this);
            serverPlayer.openMenu(this);
        }
        return ActionResultType.CONSUME;
    }

    @Override
    public net.minecraft.util.text.ITextComponent getDisplayName() {
        CivilizationType civ = getCivilization();
        if (civ == null) {
            return super.getDisplayName();
        }
        return new net.minecraft.util.text.TranslationTextComponent("quest.gui.title", civ.displayName());
    }

    @Nullable
    @Override
    public Container createMenu(int id, net.minecraft.entity.player.PlayerInventory inventory, PlayerEntity player) {
        return new LordMenu(id, inventory, this);
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (random.nextFloat() < 0.35f) {
            spawnAtLocation(new ItemStack(net.torocraft.toroquest.ModItems.ROYAL_HELMET.get()));
        }
    }
}
