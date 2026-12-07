package net.torocraft.toroquest.civilization;

import net.minecraft.util.Direction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.network.ModNetwork;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID)
public class PlayerCiv {
    @CapabilityInject(PlayerCiv.class)
    public static Capability<PlayerCiv> CAP = null;

    public static void register() {
        CapabilityManager.INSTANCE.register(PlayerCiv.class, new Capability.IStorage<PlayerCiv>() {
            @Override
            public INBT writeNBT(Capability<PlayerCiv> capability, PlayerCiv instance, Direction side) {
                return instance.save();
            }

            @Override
            public void readNBT(Capability<PlayerCiv> capability, PlayerCiv instance, Direction side, INBT nbt) {
                if (nbt instanceof CompoundNBT) {
                    instance.load((CompoundNBT) nbt);
                }
            }
        }, PlayerCiv::new);
    }

    private final Map<CivilizationType, Integer> reputation = new EnumMap<>(CivilizationType.class);
    public int lastCellX = Integer.MIN_VALUE;
    public int lastCellZ = Integer.MIN_VALUE;
    public boolean inside;
    @Nullable public CompoundNBT offer;
    @Nullable public CompoundNBT quest;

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

    public CompoundNBT save() {
        CompoundNBT tag = new CompoundNBT();
        ListNBT list = new ListNBT();
        for (Map.Entry<CivilizationType, Integer> entry : reputation.entrySet()) {
            CompoundNBT row = new CompoundNBT();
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

    public void load(CompoundNBT tag) {
        reputation.clear();
        ListNBT list = tag.getList("reputations", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT row = list.getCompound(i);
            try {
                reputation.put(CivilizationType.valueOf(row.getString("civ")), row.getInt("rep"));
            } catch (IllegalArgumentException ignored) {
            }
        }
        lastCellX = tag.contains("cellX") ? tag.getInt("cellX") : Integer.MIN_VALUE;
        lastCellZ = tag.contains("cellZ") ? tag.getInt("cellZ") : Integer.MIN_VALUE;
        inside = tag.getBoolean("inside");
        offer = tag.contains("offer") ? tag.getCompound("offer") : null;
        quest = tag.contains("quest") ? tag.getCompound("quest") : null;
    }

    public static LazyOptional<PlayerCiv> get(PlayerEntity player) {
        return player.getCapability(CAP);
    }

    public static void sync(ServerPlayerEntity player) {
        get(player).ifPresent(civ -> ModNetwork.sendCiv(player, net.torocraft.toroquest.quest.QuestLogic.view(player, civ)));
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof PlayerEntity) {
            Provider provider = new Provider();
            event.addCapability(new ResourceLocation(ToroQuest.MODID, "player_civ"), provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().getCapability(CAP).ifPresent(old ->
                event.getPlayer().getCapability(CAP).ifPresent(now -> now.copy(old)));
        if (event.getPlayer() instanceof ServerPlayerEntity) { ServerPlayerEntity serverPlayer = (ServerPlayerEntity) event.getPlayer();
            sync(serverPlayer);
        }
    }

    public static final class Provider implements ICapabilitySerializable<CompoundNBT> {
        private final PlayerCiv data = new PlayerCiv();
        private final LazyOptional<PlayerCiv> optional = LazyOptional.of(() -> data);

        @Override
        public @Nonnull <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
            return cap == CAP ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundNBT serializeNBT() {
            return data.save();
        }

        @Override
        public void deserializeNBT(CompoundNBT tag) {
            data.load(tag);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
