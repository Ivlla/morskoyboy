package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.client.TerminalScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ClientboundCrewListPacket {
    final List<CrewMember> crew;

    public static class CrewMember {
        public final String name;
        public final String uuid;
        public final String role; // "pilot", "sailor", "paratrooper"
        public final boolean isCaptain;
        public final boolean isCommander;

        public CrewMember(String name, String uuid, String role, boolean isCaptain, boolean isCommander) {
            this.name = name;
            this.uuid = uuid;
            this.role = role;
            this.isCaptain = isCaptain;
            this.isCommander = isCommander;
        }
    }

    public ClientboundCrewListPacket(List<CrewMember> crew) {
        this.crew = crew;
    }

    public static void encode(ClientboundCrewListPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.crew.size());
        for (CrewMember member : msg.crew) {
            buf.writeUtf(member.name);
            buf.writeUtf(member.uuid);
            buf.writeUtf(member.role);
            buf.writeBoolean(member.isCaptain);
            buf.writeBoolean(member.isCommander);
        }
    }

    public static ClientboundCrewListPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<CrewMember> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(new CrewMember(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readBoolean()));
        }
        return new ClientboundCrewListPacket(list);
    }

    public static void handle(ClientboundCrewListPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleCrewList(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}