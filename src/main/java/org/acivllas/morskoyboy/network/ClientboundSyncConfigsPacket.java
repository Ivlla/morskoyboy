package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.config.ModConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ClientboundSyncConfigsPacket {
    final List<ModConfigManager.MarketProduct> market;
    final List<ModConfigManager.KitDefinition> kits;

    public ClientboundSyncConfigsPacket(List<ModConfigManager.MarketProduct> market, List<ModConfigManager.KitDefinition> kits) {
        this.market = market;
        this.kits = kits;
    }

    public static void encode(ClientboundSyncConfigsPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.market.size());
        for (ModConfigManager.MarketProduct p : msg.market) {
            buf.writeUtf(p.id);
            buf.writeUtf(p.name);
            buf.writeInt(p.price);
            buf.writeUtf(p.category);
            buf.writeUtf(p.icon);
            buf.writeUtf(p.blockId != null ? p.blockId : "");
            buf.writeUtf(p.nbt != null ? p.nbt : "");
            buf.writeUtf(p.itemNbt != null ? p.itemNbt : "");
            buf.writeUtf(p.team != null ? p.team : "all");
        }

        buf.writeInt(msg.kits.size());
        for (ModConfigManager.KitDefinition k : msg.kits) {
            buf.writeUtf(k.id);
            buf.writeUtf(k.name);
            buf.writeInt(k.price);
            buf.writeUtf(k.category);
            buf.writeUtf(k.icon);
            buf.writeInt(k.cooldownSeconds);
            buf.writeUtf(k.team != null ? k.team : "all");

            buf.writeInt(k.items.size());
            for (ModConfigManager.KitItem item : k.items) {
                buf.writeUtf(item.item);
                buf.writeInt(item.count);
                buf.writeUtf(item.nbt != null ? item.nbt : ""); // Синхронизируем NBT строку
            }
        }
    }

    public static ClientboundSyncConfigsPacket decode(FriendlyByteBuf buf) {
        int mSize = buf.readInt();
        List<ModConfigManager.MarketProduct> market = new ArrayList<>(mSize);
        for (int i = 0; i < mSize; i++) {
            ModConfigManager.MarketProduct product = new ModConfigManager.MarketProduct(
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readInt(),
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readUtf(),
                    "all"
            );
            product.itemNbt = buf.readUtf();
            product.team = buf.readUtf();
            market.add(product);
        }

        int kSize = buf.readInt();
        List<ModConfigManager.KitDefinition> kits = new ArrayList<>(kSize);
        for (int i = 0; i < kSize; i++) {
            String id = buf.readUtf();
            String name = buf.readUtf();
            int price = buf.readInt();
            String category = buf.readUtf();
            String icon = buf.readUtf();
            int cd = buf.readInt();
            String team = buf.readUtf();

            int itemsSize = buf.readInt();
            List<ModConfigManager.KitItem> items = new ArrayList<>(itemsSize);
            for (int j = 0; j < itemsSize; j++) {
                items.add(new ModConfigManager.KitItem(buf.readUtf(), buf.readInt(), buf.readUtf())); // Считываем NBT строку
            }
            kits.add(new ModConfigManager.KitDefinition(id, name, price, category, icon, cd, items, team));
        }

        return new ClientboundSyncConfigsPacket(market, kits);
    }

    public static void handle(ClientboundSyncConfigsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> ClientPacketHandler.handleSyncConfigs(msg));
        });
        ctx.get().setPacketHandled(true);
    }
}