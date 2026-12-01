package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class ClientboundSetFlagsHudPacket {
    private final boolean visible;
    public ClientboundSetFlagsHudPacket(boolean visible) { this.visible = visible; }
    public static void encode(ClientboundSetFlagsHudPacket msg, FriendlyByteBuf buf) { buf.writeBoolean(msg.visible); }
    public static ClientboundSetFlagsHudPacket decode(FriendlyByteBuf buf) { return new ClientboundSetFlagsHudPacket(buf.readBoolean()); }
    public static void handle(ClientboundSetFlagsHudPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> org.acivllas.morskoyboy.client.FlagsHudOverlay.setVisible(msg.visible)));
        ctx.get().setPacketHandled(true);
    }
}
