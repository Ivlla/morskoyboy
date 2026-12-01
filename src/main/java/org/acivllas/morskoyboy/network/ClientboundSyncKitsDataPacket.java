package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.ShelveScreen;

import java.util.function.Supplier;

public class ClientboundSyncKitsDataPacket {
    final int count;
    final long cooldown;
    final String kitId;

    public ClientboundSyncKitsDataPacket(int count, long cooldown, String kitId) {
        this.count = count;
        this.cooldown = cooldown;
        this.kitId = kitId;
    }

    public static void encode(ClientboundSyncKitsDataPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.count);
        buf.writeLong(msg.cooldown);
        buf.writeUtf(msg.kitId);
    }

    public static ClientboundSyncKitsDataPacket decode(FriendlyByteBuf buf) {
        return new ClientboundSyncKitsDataPacket(buf.readInt(), buf.readLong(), buf.readUtf());
    }

    public static void handle(ClientboundSyncKitsDataPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleSyncKitsData(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}