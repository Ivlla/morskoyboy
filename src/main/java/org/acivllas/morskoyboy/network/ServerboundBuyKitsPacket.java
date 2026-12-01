package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.data.TeamBalancesData;
import org.acivllas.morskoyboy.delivery.DeliveryManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ServerboundBuyKitsPacket {
    private final List<String> kitIds;

    public ServerboundBuyKitsPacket(List<String> kitIds) {
        this.kitIds = kitIds;
    }

    public static void encode(ServerboundBuyKitsPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.kitIds.size());
        for (String id : msg.kitIds) {
            buf.writeUtf(id);
        }
    }

    public static ServerboundBuyKitsPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readUtf());
        }
        return new ServerboundBuyKitsPacket(list);
    }

    public static void handle(ServerboundBuyKitsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamBalancesData balanceData = TeamBalancesData.get(player.level());
            DeliveryManager deliveryManager = player.serverLevel().getDataStorage().computeIfAbsent(DeliveryManager::load, DeliveryManager::new, "deliveries");

            if (deliveryManager.isDeliveryActive(teamName, 1)) {
                player.sendSystemMessage(Component.literal("§cСлужба доставки наборов занята!"));
                return;
            }

            int totalPrice = 0;
            List<String> kitsToDeliver = new ArrayList<>();

            for (String id : msg.kitIds) {
                ModConfigManager.KitDefinition kit = ModConfigManager.kitDefinitions.stream()
                        .filter(k -> k.id.equals(id)).findFirst().orElse(null);
                if (kit != null) {
                    String kitTeam = kit.team != null ? kit.team.toLowerCase() : "all";
                    if (kitTeam.equals("all") || kitTeam.equals(teamName)) {
                        // Покупаются пачкой по 5 штук
                        totalPrice += (kit.price * 5);
                        kitsToDeliver.add(kit.id);
                    }
                }
            }

            if (totalPrice == 0 || kitsToDeliver.isEmpty()) return;

            if (balanceData.getBalance(teamName) >= totalPrice) {
                balanceData.addBalance(teamName, -totalPrice);
                balanceData.syncToTeam(player.serverLevel(), teamName);

                for (String kitId : kitsToDeliver) {
                    deliveryManager.addDelivery(teamName, kitId, 1200, 1);
                }

                player.sendSystemMessage(Component.literal("§aЗаказ наборов оформлен! Доставка отправлена в ваш сектор."));
            } else {
                player.sendSystemMessage(Component.literal("§cНедостаточно средств на балансе команды!"));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}