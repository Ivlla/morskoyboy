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

public class ServerboundShopBuyPacket {
    private final List<String> productIds;

    public ServerboundShopBuyPacket(List<String> productIds) {
        this.productIds = productIds;
    }

    public static void encode(ServerboundShopBuyPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.productIds.size());
        for (String id : msg.productIds) {
            buf.writeUtf(id);
        }
    }

    public static ServerboundShopBuyPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readUtf());
        }
        return new ServerboundShopBuyPacket(list);
    }

    public static void handle(ServerboundShopBuyPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamBalancesData balanceData = TeamBalancesData.get(player.level());
            DeliveryManager deliveryManager = player.serverLevel().getDataStorage().computeIfAbsent(DeliveryManager::load, DeliveryManager::new, "deliveries");

            if (deliveryManager.isDeliveryActive(teamName, 0)) {
                player.sendSystemMessage(Component.literal("§cСлужба доставки техники занята! Дождитесь окончания текущей доставки."));
                return;
            }

            int totalPrice = 0;
            List<String> validProductIds = new ArrayList<>();

            for (String id : msg.productIds) {
                ModConfigManager.MarketProduct product = ModConfigManager.marketProducts.stream()
                        .filter(p -> p.id.equals(id))
                        .findFirst()
                        .orElse(null);
                if (product != null) {
                    String productTeam = product.team != null ? product.team.toLowerCase() : "all";
                    if (productTeam.equals("all") || productTeam.equals(teamName)) {
                        totalPrice += product.price;
                        validProductIds.add(product.id);
                    }
                }
            }

            if (totalPrice == 0 || validProductIds.isEmpty()) return;

            if (balanceData.getBalance(teamName) >= totalPrice) {
                balanceData.addBalance(teamName, -totalPrice);
                balanceData.syncToTeam(player.serverLevel(), teamName);

                // Добавляем задачу доставки отдельно для каждого купленного товара
                for (String productId : validProductIds) {
                    deliveryManager.addDelivery(teamName, productId, 1200, 0);
                }

                player.sendSystemMessage(Component.literal("§aЗаказ оформлен! Техника отправлена в ваш сектор."));
            } else {
                player.sendSystemMessage(Component.literal("§cНедостаточно средств на счету команды!"));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}