package org.acivllas.morskoyboy.network.map;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.map.MapClientData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ClientboundSyncMapPlayersPacket {
    private final List<MapPlayerDTO> players;

    public ClientboundSyncMapPlayersPacket(List<MapPlayerDTO> players) {
        this.players = players;
    }

    public static void encode(ClientboundSyncMapPlayersPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.players.size());
        for (MapPlayerDTO p : msg.players) {
            p.encode(buf);
        }
    }

    public static ClientboundSyncMapPlayersPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<MapPlayerDTO> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(MapPlayerDTO.decode(buf));
        }
        return new ClientboundSyncMapPlayersPacket(list);
    }

    public static void handle(ClientboundSyncMapPlayersPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                MapClientData.MAP_PLAYERS.clear();
                for (MapPlayerDTO p : msg.players) {
                    MapClientData.MAP_PLAYERS.put(p.uuid, p);
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }
}