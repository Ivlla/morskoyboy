package org.acivllas.morskoyboy.network.map;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.map.MapClientData;

import java.util.function.Supplier;

public class ClientboundSyncMapConfigPacket {
    private final int centerX, centerZ, sizeBlocks;
    private final String mapTexture;

    public ClientboundSyncMapConfigPacket(int centerX, int centerZ, int sizeBlocks, String mapTexture) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.sizeBlocks = sizeBlocks;
        this.mapTexture = mapTexture;
    }

    public static void encode(ClientboundSyncMapConfigPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.centerX);
        buf.writeInt(msg.centerZ);
        buf.writeInt(msg.sizeBlocks);
        buf.writeUtf(msg.mapTexture);
    }

    public static ClientboundSyncMapConfigPacket decode(FriendlyByteBuf buf) {
        return new ClientboundSyncMapConfigPacket(
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readUtf()
        );
    }

    public static void handle(ClientboundSyncMapConfigPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                MapClientData.mapCenterX = msg.centerX;
                MapClientData.mapCenterZ = msg.centerZ;
                MapClientData.mapSizeBlocks = msg.sizeBlocks;
                MapClientData.currentMapImage = msg.mapTexture;
            });
        });
        ctx.get().setPacketHandled(true);
    }
}