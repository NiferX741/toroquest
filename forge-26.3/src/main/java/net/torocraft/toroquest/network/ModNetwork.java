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

public final class ModNetwork {
    @SuppressWarnings("unchecked")
    public static final Channel<CustomPacketPayload> CHANNEL = (Channel<CustomPacketPayload>) ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(ToroQuest.MODID, "main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .clientbound()
            .addMain(SyncCivPacket.TYPE, SyncCivPacket.STREAM_CODEC, SyncCivPacket::handle)
            .build();

    private ModNetwork() {}

    public static void init() {
        ToroQuest.LOG.debug("Registered channel {}", CHANNEL.getName());
    }

    public static void sendCiv(ServerPlayer player, CompoundTag tag) {
        CHANNEL.send(new SyncCivPacket(tag), PacketDistributor.PLAYER.with(player));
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
}
