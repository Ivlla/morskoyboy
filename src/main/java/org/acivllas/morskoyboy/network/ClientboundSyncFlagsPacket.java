package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class ClientboundSyncFlagsPacket {
    final int redFlags;
    final int blueFlags;
    final boolean gameStarted;

    public ClientboundSyncFlagsPacket(int redFlags, int blueFlags, boolean gameStarted) {
        this.redFlags = redFlags;
        this.blueFlags = blueFlags;
        this.gameStarted = gameStarted;
    }

    public static void encode(ClientboundSyncFlagsPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.redFlags);
        buf.writeInt(msg.blueFlags);
        buf.writeBoolean(msg.gameStarted);
    }

    public static ClientboundSyncFlagsPacket decode(FriendlyByteBuf buf) {
        return new ClientboundSyncFlagsPacket(buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(ClientboundSyncFlagsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleSyncFlags(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}