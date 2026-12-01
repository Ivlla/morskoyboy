package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.MorskoyBoy;

import java.util.Set;
import java.util.function.Supplier;

public class ServerboundSelectRadioChannelPacket {
    private static final Set<String> CHANNELS = Set.of(
            "team", "captain", "pilot", "paratrooper", "sailor",
            "commander_paratrooper", "commander_sailor"
    );
    private final String channel;

    public ServerboundSelectRadioChannelPacket(String channel) { this.channel = channel; }
    public static void encode(ServerboundSelectRadioChannelPacket msg, FriendlyByteBuf buf) { buf.writeUtf(msg.channel, 32); }
    public static ServerboundSelectRadioChannelPacket decode(FriendlyByteBuf buf) { return new ServerboundSelectRadioChannelPacket(buf.readUtf(32)); }

    public static void handle(ServerboundSelectRadioChannelPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !CHANNELS.contains(msg.channel)) return;
            boolean hasRadio = player.getMainHandItem().is(MorskoyBoy.WALKIE_TALKIE.get())
                    || player.getOffhandItem().is(MorskoyBoy.WALKIE_TALKIE.get());
            if (!hasRadio) return;
            player.getPersistentData().putString("morskoyboy_radio_channel", msg.channel);
            player.sendSystemMessage(Component.literal("§b[Рация] Канал переключён: §f" + msg.channel));
        });
        ctx.get().setPacketHandled(true);
    }
}