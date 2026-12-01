package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.RoleSelectionScreen;

import java.util.function.Supplier;

public class ClientboundOpenRoleSelectionPacket {
    final int pilotCount;
    final int sailorCount;

    public ClientboundOpenRoleSelectionPacket(int pilotCount, int sailorCount) {
        this.pilotCount = pilotCount;
        this.sailorCount = sailorCount;
    }

    public static void encode(ClientboundOpenRoleSelectionPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.pilotCount);
        buf.writeInt(msg.sailorCount);
    }

    public static ClientboundOpenRoleSelectionPacket decode(FriendlyByteBuf buf) {
        return new ClientboundOpenRoleSelectionPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(ClientboundOpenRoleSelectionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleOpenRoleSelection(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}