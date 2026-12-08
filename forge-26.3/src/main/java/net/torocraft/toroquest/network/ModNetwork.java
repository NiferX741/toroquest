package net.torocraft.toroquest.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.entity.ToroEntity;

public final class ModNetwork {
    @SuppressWarnings("unchecked")
    public static final Channel<CustomPacketPayload> CHANNEL = (Channel<CustomPacketPayload>) ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .clientbound()
            .addMain(SyncCivPacket.TYPE, SyncCivPacket.STREAM_CODEC, SyncCivPacket::handle)
            .serverbound()
            .addMain(ChargePacket.TYPE, ChargePacket.STREAM_CODEC, ChargePacket::handle)
            .build();

    private ModNetwork() {}

    public static void init() {
        ToroQuest.LOG.debug("Registered channel {}", CHANNEL.getName());
    }

    public static void sendCiv(ServerPlayer player, CompoundTag tag) {
        CHANNEL.send(new SyncCivPacket(tag), PacketDistributor.PLAYER.with(player));
    }

    public static void sendCharge() {
        CHANNEL.send(new ChargePacket(), PacketDistributor.SERVER.noArg());
    }

    public record SyncCivPacket(CompoundTag tag) implements CustomPacketPayload {
        public static final Type<SyncCivPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "sync_civ"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncCivPacket> STREAM_CODEC = StreamCodec.of(
                (buf, msg) -> buf.writeNbt(msg.tag()),
                buf -> {
                    CompoundTag tag = buf.readNbt();
                    return new SyncCivPacket(tag == null ? new CompoundTag() : tag);
                });

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncCivPacket msg, CustomPayloadEvent.Context ctx) {
            ctx.enqueueWork(() -> ClientCivState.read(msg.tag()));
        }
    }

    public record ChargePacket() implements CustomPacketPayload {
        public static final Type<ChargePacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "toro_charge"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ChargePacket> STREAM_CODEC = StreamCodec.unit(new ChargePacket());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ChargePacket msg, CustomPayloadEvent.Context ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null && player.getVehicle() instanceof ToroEntity toro) {
                    toro.tryMountedCharge();
                }
            });
        }
    }
}
