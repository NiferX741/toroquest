package net.torocraft.toroquest.civilization;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.network.ModNetwork;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID)
public class PlayerCiv {
    public static final Capability<PlayerCiv> CAP = CapabilityManager.get(new CapabilityToken<>() {});

    private final Map<CivilizationType, Integer> reputation = new EnumMap<>(CivilizationType.class);
    public int lastCellX = Integer.MIN_VALUE;
    public int lastCellZ = Integer.MIN_VALUE;
    public boolean inside;
    @Nullable public CompoundTag offer;
    @Nullable public CompoundTag quest;

    public int reputation(CivilizationType type) {
        return reputation.getOrDefault(type, 0);
    }

    public ReputationLevel level(CivilizationType type) {
        return ReputationLevel.fromReputation(reputation(type));
    }

    public void setReputation(CivilizationType type, int value) {
        reputation.put(type, value);
    }

    public int adjust(CivilizationType type, int delta) {
        int next = reputation(type) + delta;
        reputation.put(type, next);
        return next;
    }

    public void copy(PlayerCiv other) {
        reputation.clear();
        reputation.putAll(other.reputation);
        lastCellX = other.lastCellX;
        lastCellZ = other.lastCellZ;
        inside = other.inside;
        offer = other.offer == null ? null : other.offer.copy();
        quest = other.quest == null ? null : other.quest.copy();
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Map.Entry<CivilizationType, Integer> entry : reputation.entrySet()) {
            CompoundTag row = new CompoundTag();
            row.putString("civ", entry.getKey().name());
            row.putInt("rep", entry.getValue());
            list.add(row);
        }
        tag.put("reputations", list);
        tag.putInt("cellX", lastCellX);
        tag.putInt("cellZ", lastCellZ);
        tag.putBoolean("inside", inside);
        if (offer != null) tag.put("offer", offer);
        if (quest != null) tag.put("quest", quest);
        return tag;
    }

    public void load(CompoundTag tag) {
        reputation.clear();
        ListTag list = tag.getListOrEmpty("reputations");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag row = list.getCompoundOrEmpty(i);
            try {
                reputation.put(CivilizationType.valueOf(row.getStringOr("civ", "")), row.getIntOr("rep", 0));
            } catch (IllegalArgumentException ignored) {
            }
        }
        lastCellX = tag.getIntOr("cellX", Integer.MIN_VALUE);
        lastCellZ = tag.getIntOr("cellZ", Integer.MIN_VALUE);
        inside = tag.getBooleanOr("inside", false);
        offer = tag.getCompound("offer").orElse(null);
        quest = tag.getCompound("quest").orElse(null);
    }

    public static LazyOptional<PlayerCiv> get(Player player) {
        return player.getCapability(CAP);
    }

    public static void sync(ServerPlayer player) {
        get(player).ifPresent(civ -> ModNetwork.sendCiv(player, net.torocraft.toroquest.quest.QuestLogic.view(player, civ)));
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent.Entities event) {
        if (event.getObject() instanceof Player) {
            Provider provider = new Provider();
            event.addCapability(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "player_civ"), provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(CAP).ifPresent(old ->
                event.getEntity().getCapability(CAP).ifPresent(now -> now.copy(old)));
        event.getOriginal().invalidateCaps();
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            sync(serverPlayer);
        }
    }

    public static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final PlayerCiv data = new PlayerCiv();
        private final LazyOptional<PlayerCiv> optional = LazyOptional.of(() -> data);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == CAP ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registryAccess) {
            return data.save();
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registryAccess, CompoundTag tag) {
            data.load(tag);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
