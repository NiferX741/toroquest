package net.torocraft.toroquest.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.torocraft.toroquest.menu.LordMenu;
import net.torocraft.toroquest.quest.QuestLogic;
import org.jetbrains.annotations.Nullable;

public class LordEntity extends CivNpc implements MenuProvider {
    public LordEntity(EntityType<? extends LordEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return npcAttributes(40, 2, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.1));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount % 200 == 0) {
            equipRoyal();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            QuestLogic.prepareTalk(serverPlayer, this);
            serverPlayer.openMenu(this);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        var civ = getCivilization();
        if (civ == null) {
            return super.getDisplayName();
        }
        return net.minecraft.network.chat.Component.translatable("quest.gui.title", civ.displayName());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new LordMenu(id, inventory, this);
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (random.nextFloat() < 0.35f) {
            spawnAtLocation(level, new ItemStack(net.torocraft.toroquest.ModItems.ROYAL_HELMET.get()));
        }
    }
}
