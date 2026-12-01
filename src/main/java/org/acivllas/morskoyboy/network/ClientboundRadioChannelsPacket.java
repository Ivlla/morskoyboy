package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

public record ClientboundRadioChannelsPacket(List<String> channels) {
    public static void encode(ClientboundRadioChannelsPacket packet, FriendlyByteBuf buf) {
        buf.writeCollection(packet.channels, (buffer, channel) -> buffer.writeUtf(channel, 32));
    }

    public static ClientboundRadioChannelsPacket decode(FriendlyByteBuf buf) {
        return new ClientboundRadioChannelsPacket(buf.readList(buffer -> buffer.readUtf(32)));
    }

    public static void handle(ClientboundRadioChannelsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.openRadioChannels(msg)));
        ctx.get().setPacketHandled(true);
    }
}
