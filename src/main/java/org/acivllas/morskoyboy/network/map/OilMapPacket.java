
package org.acivllas.morskoyboy.network.map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.map.MapClientData;
import org.acivllas.morskoyboy.client.OilRigSound;
import org.acivllas.morskoyboy.data.OilFields;

import java.util.List;
import java.util.function.Supplier;

public record OilMapPacket(ResourceLocation dimension, List<Marker> markers, List<Speaker> speakers) {

    public record Speaker(BlockPos pos, int rigId) {}

    public record Marker(
            BlockPos pos,
            boolean central,
            boolean active,
            String owner,
            String challenger,
            int seconds,
            boolean contested,
            int stock,
            int radius,
            int fuseSecondsLeft,
            int rigId
    ) {
        public Marker(OilFields.Field f, long now, String viewerTeam) {
            this(
                    f.pos,
                    f.central,
                    f.active(now),
                    f.owner,
                    f.challenger,
                    f.progress,
                    f.contested,
                    !f.owner.isEmpty() && f.owner.equals(viewerTeam) ? f.stock : -1,
                    f.radius,
                    f.fuseSecondsLeft(now),
                    f.rigId()
            );
        }
    }

    public static void encode(OilMapPacket packet, FriendlyByteBuf buf) {
        buf.writeResourceLocation(packet.dimension());

        buf.writeCollection(packet.markers(), (b, m) -> {
            b.writeBlockPos(m.pos());
            b.writeBoolean(m.central());
            b.writeBoolean(m.active());
            b.writeUtf(m.owner());
            b.writeUtf(m.challenger());
            b.writeVarInt(m.seconds());
            b.writeBoolean(m.contested());
            b.writeVarInt(m.stock());
            b.writeVarInt(m.radius());
            b.writeVarInt(m.fuseSecondsLeft());
            b.writeVarInt(m.rigId());
        });

        buf.writeCollection(packet.speakers(), (b, s) -> {
            b.writeBlockPos(s.pos());
            b.writeVarInt(s.rigId());
        });
    }

    public static OilMapPacket decode(FriendlyByteBuf buf) {
        ResourceLocation dimension = buf.readResourceLocation();

        List<Marker> markers = buf.readList(b -> new Marker(
                b.readBlockPos(),
                b.readBoolean(),
                b.readBoolean(),
                b.readUtf(),
                b.readUtf(),
                b.readVarInt(),
                b.readBoolean(),
                b.readVarInt(),
                b.readVarInt(),
                b.readVarInt(),
                b.readVarInt()
        ));

        List<Speaker> speakers = buf.readList(b -> new Speaker(
                b.readBlockPos(),
                b.readVarInt()
        ));

        return new OilMapPacket(dimension, markers, speakers);
    }

    public static void handle(OilMapPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> {
                    MapClientData.oil = packet;
                    OilRigSound.update(packet);
                }
        ));

        context.setPacketHandled(true);
    }
}
