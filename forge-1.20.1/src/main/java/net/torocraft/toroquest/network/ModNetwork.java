package net.torocraft.toroquest.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.entity.ToroEntity;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ToroQuest.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int id;

    private ModNetwork() {}

    public static void init() {
        CHANNEL.registerMessage(id++, SyncCivPacket.class, SyncCivPacket::encode, SyncCivPacket::decode, SyncCivPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ChargePacket.class, ChargePacket::encode, ChargePacket::decode, ChargePacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendCharge() {
        CHANNEL.sendToServer(new ChargePacket());
    }

    public static void sendCiv(ServerPlayer player, CompoundTag tag) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncCivPacket(tag));
    }

    public static final class SyncCivPacket {
        public final CompoundTag tag;

        public SyncCivPacket(CompoundTag tag) {
            this.tag = tag;
        }

        public static void encode(SyncCivPacket msg, FriendlyByteBuf buf) {
            buf.writeNbt(msg.tag);
        }

        public static SyncCivPacket decode(FriendlyByteBuf buf) {
            CompoundTag tag = buf.readNbt();
            return new SyncCivPacket(tag == null ? new CompoundTag() : tag);
        }

        public static void handle(SyncCivPacket msg, java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientCivState.read(msg.tag));
            ctx.get().setPacketHandled(true);
        }
    }

    public static final class ChargePacket {
        public static void encode(ChargePacket msg, FriendlyByteBuf buf) {
        }

        public static ChargePacket decode(FriendlyByteBuf buf) {
            return new ChargePacket();
        }

        public static void handle(ChargePacket msg, java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null && player.getVehicle() instanceof ToroEntity) {
                    ((ToroEntity) player.getVehicle()).tryMountedCharge();
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
