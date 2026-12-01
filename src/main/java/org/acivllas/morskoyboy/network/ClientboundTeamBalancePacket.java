package org.acivllas.morskoyboy.network;

import org.acivllas.morskoyboy.client.TerminalScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class ClientboundTeamBalancePacket {
    final int balance;

    public ClientboundTeamBalancePacket(int balance) {
        this.balance = balance;
    }

    public static void encode(ClientboundTeamBalancePacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.balance);
    }

    public static ClientboundTeamBalancePacket decode(FriendlyByteBuf buf) {
        return new ClientboundTeamBalancePacket(buf.readInt());
    }

    public static void handle(ClientboundTeamBalancePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleTeamBalance(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}