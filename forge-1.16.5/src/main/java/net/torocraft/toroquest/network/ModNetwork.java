package net.torocraft.toroquest.network;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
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

    public static void sendCiv(ServerPlayerEntity player, CompoundNBT tag) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncCivPacket(tag));
    }

    public static final class SyncCivPacket {
        public final CompoundNBT tag;

        public SyncCivPacket(CompoundNBT tag) {
            this.tag = tag;
        }

        public static void encode(SyncCivPacket msg, PacketBuffer buf) {
            buf.writeNbt(msg.tag);
        }

        public static SyncCivPacket decode(PacketBuffer buf) {
            CompoundNBT tag = buf.readNbt();
            return new SyncCivPacket(tag == null ? new CompoundNBT() : tag);
        }

        public static void handle(SyncCivPacket msg, java.util.function.Supplier<net.minecraftforge.fml.network.NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientCivState.read(msg.tag));
            ctx.get().setPacketHandled(true);
        }
    }

    public static final class ChargePacket {
        public static void encode(ChargePacket msg, PacketBuffer buf) {
        }

        public static ChargePacket decode(PacketBuffer buf) {
            return new ChargePacket();
        }

        public static void handle(ChargePacket msg, java.util.function.Supplier<net.minecraftforge.fml.network.NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayerEntity player = ctx.get().getSender();
                if (player != null && player.getVehicle() instanceof ToroEntity) {
                    ((ToroEntity) player.getVehicle()).tryMountedCharge();
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
