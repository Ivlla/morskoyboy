package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.TerminalScreen;
import java.util.function.Supplier;

public class ClientboundCasinoResultPacket {
    final int slot1;
    final int slot2;
    final int slot3;
    final int winAmount;

    public ClientboundCasinoResultPacket(int slot1, int slot2, int slot3, int winAmount) {
        this.slot1 = slot1;
        this.slot2 = slot2;
        this.slot3 = slot3;
        this.winAmount = winAmount;
    }

    public static void encode(ClientboundCasinoResultPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.slot1);
        buf.writeInt(msg.slot2);
        buf.writeInt(msg.slot3);
        buf.writeInt(msg.winAmount);
    }

    public static ClientboundCasinoResultPacket decode(FriendlyByteBuf buf) {
        return new ClientboundCasinoResultPacket(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(ClientboundCasinoResultPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleCasinoResult(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}