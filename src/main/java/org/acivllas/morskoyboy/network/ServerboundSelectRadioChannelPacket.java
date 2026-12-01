package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.MorskoyBoy;

import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.item.RadioChannels;
import java.util.function.Supplier;

public class ServerboundSelectRadioChannelPacket {
    private final String channel;

    public ServerboundSelectRadioChannelPacket(String channel) { this.channel = channel; }
    public static void encode(ServerboundSelectRadioChannelPacket msg, FriendlyByteBuf buf) { buf.writeUtf(msg.channel, 32); }
    public static ServerboundSelectRadioChannelPacket decode(FriendlyByteBuf buf) { return new ServerboundSelectRadioChannelPacket(buf.readUtf(32)); }

    public static void handle(ServerboundSelectRadioChannelPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            boolean hasRadio = player.getMainHandItem().is(MorskoyBoy.WALKIE_TALKIE.get())
                    || player.getOffhandItem().is(MorskoyBoy.WALKIE_TALKIE.get());
            if (!hasRadio) return;
            var team = player.getTeam();
            if (team == null) {
                player.displayClientMessage(Component.literal("Для связи нужна команда"), true);
                return;
            }
            var channels = RadioChannels.member(player, TeamRolesData.get(player.level()), team.getName()).channels();
            if (msg.channel.isEmpty()) {
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ClientboundRadioChannelsPacket(channels));
                return;
            }
            if (!channels.contains(msg.channel)) return;
            player.getPersistentData().putString(RadioChannels.SELECTION, msg.channel);
            player.sendSystemMessage(Component.literal("§b[Рация] Канал переключён: §f" + RadioChannels.label(msg.channel)));
        });
        ctx.get().setPacketHandled(true);
    }
}