package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.TerminalScreen;
import java.util.function.Supplier;

public class ClientboundDeliveryStatusPacket {
    final int ticksRemaining;
    final int totalDuration;
    final int type; // 0 - техника, 1 - наборы

    public ClientboundDeliveryStatusPacket(int ticksRemaining, int totalDuration, int type) {
        this.ticksRemaining = ticksRemaining;
        this.totalDuration = totalDuration;
        this.type = type;
    }

    public static void encode(ClientboundDeliveryStatusPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.ticksRemaining);
        buf.writeInt(msg.totalDuration);
        buf.writeInt(msg.type);
    }

    public static ClientboundDeliveryStatusPacket decode(FriendlyByteBuf buf) {
        return new ClientboundDeliveryStatusPacket(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(ClientboundDeliveryStatusPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleDeliveryStatus(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}