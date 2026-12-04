package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import org.acivllas.morskoyboy.config.ConfigItems;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.config.RoleConfig;
import org.acivllas.morskoyboy.config.WorldEventConfig;

import java.util.List;
import java.util.function.Supplier;

public class ServerboundAdminConfigPacket {
    private final String section, id, name, category, extra, entries;
    private final int price, value2, value3, value4;

    public ServerboundAdminConfigPacket(String section, String id, String name, int price, String category,
                                        String extra, String entries, int value2, int value3, int value4) {
        this.section = section; this.id = id; this.name = name; this.price = price;
        this.category = category; this.extra = extra; this.entries = entries;
        this.value2 = value2; this.value3 = value3; this.value4 = value4;
    }

    public static void encode(ServerboundAdminConfigPacket p, FriendlyByteBuf b) {
        b.writeUtf(p.section, 32); b.writeUtf(p.id, 128); b.writeUtf(p.name, 128);
        b.writeInt(p.price); b.writeUtf(p.category, 64); b.writeUtf(p.extra);
        b.writeUtf(p.entries); b.writeInt(p.value2); b.writeInt(p.value3); b.writeInt(p.value4);
    }

    public static ServerboundAdminConfigPacket decode(FriendlyByteBuf b) {
        return new ServerboundAdminConfigPacket(b.readUtf(32), b.readUtf(128), b.readUtf(128), b.readInt(),
                b.readUtf(64), b.readUtf(), b.readUtf(), b.readInt(), b.readInt(), b.readInt());
    }

    public static void handle(ServerboundAdminConfigPacket p, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.hasPermissions(2)
                    || !(player.containerMenu instanceof org.acivllas.morskoyboy.menu.AdminConfigMenu menu)
                    || !menu.stillValid(player)) return;
            try {
                boolean creating = p.section.startsWith("create_");
                String section = creating ? p.section.substring(7) : p.section;
                if (creating) {
                    boolean exists = switch (section) {
                        case "market" -> ModConfigManager.marketProducts.stream().anyMatch(v -> v.id.equals(p.id));
                        case "kit" -> ModConfigManager.kitDefinitions.stream().anyMatch(v -> v.id.equals(p.id));
                        case "ore" -> p.id.equals("morskoyboy:oil_barrel") || ModConfigManager.orePrices.stream().anyMatch(v -> v.id.equals(p.id));
                        case "role" -> p.id.equalsIgnoreCase("captain")
                                ? RoleConfig.captainKits.stream().anyMatch(v -> p.name.equalsIgnoreCase(v.team))
                                : RoleConfig.roleKits.stream().anyMatch(v -> p.id.equalsIgnoreCase(v.role) && p.name.equalsIgnoreCase(v.team));
                        default -> throw new IllegalArgumentException("Неизвестный раздел");
                    };
                    if (exists) throw new IllegalArgumentException("Запись с таким ID уже существует");
                }
                switch (section) {
                    case "market" -> saveMarket(p);
                    case "kit" -> saveKit(p);
                    case "events" -> saveEvents(p);
                    case "ore" -> saveOre(p);
                    case "role" -> saveRole(p);
                    case "delete_market" -> { ModConfigManager.marketProducts.removeIf(v -> v.id.equals(p.id)); ModConfigManager.saveMarketConfig(); }
                    case "delete_kit" -> { ModConfigManager.kitDefinitions.removeIf(v -> v.id.equals(p.id)); ModConfigManager.saveNaborConfig(); }
                    case "delete_ore" -> { ModConfigManager.orePrices.removeIf(v -> v.id.equals(p.id)); ModConfigManager.saveOreConfig(); }
                    case "delete_role" -> { RoleConfig.roleKits.removeIf(v -> v.role.equalsIgnoreCase(p.id) && v.team.equalsIgnoreCase(p.name)); if (p.id.equalsIgnoreCase("captain")) RoleConfig.captainKits.removeIf(v -> v.team.equalsIgnoreCase(p.name)); RoleConfig.save(); }
                    default -> throw new IllegalArgumentException("Неизвестный раздел");
                }
                MorskoyBoy.CHANNEL.send(PacketDistributor.ALL.noArg(),
                        new ClientboundSyncConfigsPacket(ModConfigManager.marketProducts, ModConfigManager.kitDefinitions));
                for (ServerPlayer viewer : player.serverLevel().getServer().getPlayerList().getPlayers()) {
                    if (viewer.containerMenu instanceof org.acivllas.morskoyboy.menu.AdminConfigMenu)
                        MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new ClientboundSyncAdminDataPacket());
                }
                player.sendSystemMessage(Component.literal("§aНастройки сохранены на сервере."));
            } catch (Exception exception) {
                player.sendSystemMessage(Component.literal("§cНе удалось сохранить: " + exception.getMessage()));
            }
        });
        context.get().setPacketHandled(true);
    }

    private static void saveMarket(ServerboundAdminConfigPacket p) {
        requireText(p.id, "ID"); requireText(p.name, "Название");
        if (p.price < 0 || p.price > 1_000_000_000) throw new IllegalArgumentException("Некорректная цена");
        var items = parseItems(p.entries, 1);
        if (items.isEmpty()) throw new IllegalArgumentException("Выбери блок");
        var entry = items.get(0);
        if (!(ForgeRegistries.ITEMS.getValue(new ResourceLocation(entry.item)) instanceof BlockItem blockItem))
            throw new IllegalArgumentException("Выбери блок");
        String blockId = ForgeRegistries.BLOCKS.getKey(blockItem.getBlock()).toString();
        var tag = ConfigItems.parseTag(entry.nbt);
        String blockNbt = tag != null && tag.contains("BlockEntityTag", 10)
                ? tag.getCompound("BlockEntityTag").toString() : "";
        ModConfigManager.MarketProduct product = ModConfigManager.marketProducts.stream()
                .filter(v -> v.id.equals(p.id)).findFirst().orElse(null);
        if (product == null) {
            product = new ModConfigManager.MarketProduct(p.id, p.name, p.price, p.category, "", blockId, blockNbt, validTeam(p.extra));
            ModConfigManager.marketProducts.add(product);
        } else {
            product.name = p.name;
            product.price = p.price;
            product.category = p.category;
            product.blockId = blockId;
            product.nbt = blockNbt;
            product.team = validTeam(p.extra);
        }
        product.itemNbt = entry.nbt;
        ModConfigManager.saveMarketConfig();
    }

    private static void saveKit(ServerboundAdminConfigPacket p) {
        requireText(p.id, "ID набора"); requireText(p.name, "Название");
        if (p.price < 0 || p.price > 1_000_000_000 || p.value2 < 0 || p.value2 > 31_536_000)
            throw new IllegalArgumentException("Проверь цену и перезарядку");
        List<ModConfigManager.KitItem> items = parseItems(p.entries, 32);
        ModConfigManager.KitDefinition kit = ModConfigManager.kitDefinitions.stream()
                .filter(v -> v.id.equals(p.id)).findFirst().orElse(null);
        if (kit == null) ModConfigManager.kitDefinitions.add(new ModConfigManager.KitDefinition(
                p.id, p.name, p.price, p.category, "", p.value2, items, validTeam(p.extra)));
        else { kit.name=p.name; kit.price=p.price; kit.category=p.category; kit.cooldownSeconds=p.value2; kit.items=items; kit.team=validTeam(p.extra); }
        ModConfigManager.saveNaborConfig();
    }

    private static List<ModConfigManager.KitItem> parseItems(String text, int limit) {
        List<ModConfigManager.KitItem> result = ConfigItems.decode(text);
        if (result == null || result.size() > limit) throw new IllegalArgumentException("Слишком много предметов");
        for (var entry : result) {
            ResourceLocation key = entry == null || entry.item == null ? null : ResourceLocation.tryParse(entry.item);
            if (key == null || !ForgeRegistries.ITEMS.containsKey(key))
                throw new IllegalArgumentException("Неизвестный предмет");
            if (entry.count < 1 || entry.count > 2304)
                throw new IllegalArgumentException("Количество предмета должно быть 1–2304");
            ConfigItems.parseTag(entry.nbt);
        }
        return result;
    }

    private static void saveRole(ServerboundAdminConfigPacket p) {
        requireText(p.id, "Роль");
        String team = p.name == null || p.name.isBlank() ? "all" : p.name.toLowerCase();
        if (!team.equals("all") && !team.equals("red") && !team.equals("blue"))
            throw new IllegalArgumentException("Команда должна быть all, red или blue");
        List<RoleConfig.RoleItem> items = parseItems(p.entries, 32).stream().map(RoleConfig.RoleItem::new).toList();
        var pieces = parseItems(p.extra, 4);
        List<String> armor = pieces.stream().map(entry -> entry.item).toList();
        List<String> armorTags = pieces.stream().map(entry -> entry.nbt).toList();
        if (p.id.equalsIgnoreCase("captain")) {
            RoleConfig.CaptainKitDefinition current = RoleConfig.captainKits.stream()
                    .filter(v -> team.equalsIgnoreCase(v.team)).findFirst().orElse(null);
            if (current == null) {
                current = new RoleConfig.CaptainKitDefinition(team, armor, items);
                RoleConfig.captainKits.add(current);
            }
            else { current.armor = armor; current.items = items; }
            current.armorTags = armorTags;
        } else {
            RoleConfig.RoleKitDefinition current = RoleConfig.roleKits.stream()
                    .filter(v -> p.id.equalsIgnoreCase(v.role) && team.equalsIgnoreCase(v.team)).findFirst().orElse(null);
            if (current == null) {
                current = new RoleConfig.RoleKitDefinition(p.id.toLowerCase(), team, armor, items);
                RoleConfig.roleKits.add(current);
            }
            else { current.armor = armor; current.items = items; }
            current.armorTags = armorTags;
        }
        RoleConfig.save();
    }

    private static void saveEvents(ServerboundAdminConfigPacket p) {
        var loot = parseItems(p.entries, 32).stream().map(WorldEventConfig.LootEntry::new).toList();
        if (p.price > 0) WorldEventConfig.settings.eruptionIntervalMinutes = clamp(p.price, 1, 10080);
        if (p.value2 > 0) WorldEventConfig.settings.supplyDropIntervalMinutes = clamp(p.value2, 1, 10080);
        if (p.value3 > 0) WorldEventConfig.settings.supplySmokeSeconds = clamp(p.value3, 1, 3600);
        if (p.value4 > 0) WorldEventConfig.settings.supplyChestLifetimeMinutes = clamp(p.value4, 1, 1440);
        WorldEventConfig.settings.supplyLoot = loot;
        WorldEventConfig.saveFromGame();
    }

    private static void saveOre(ServerboundAdminConfigPacket p) {
        requireText(p.id, "ID предмета");
        ResourceLocation id = ResourceLocation.tryParse(p.id);
        if (id == null || ForgeRegistries.ITEMS.getValue(id) == null) throw new IllegalArgumentException("Предмет не найден");
        if (p.price < 0 || p.price > 1_000_000_000) throw new IllegalArgumentException("Некорректная цена");
        if (p.id.equals("morskoyboy:oil_barrel")) {
            WorldEventConfig.settings.oilBarrelPrice = p.price;
            WorldEventConfig.saveFromGame();
            return;
        }
        ModConfigManager.OrePrice old = ModConfigManager.orePrices.stream().filter(v -> v.id.equals(p.id)).findFirst().orElse(null);
        if (old == null) ModConfigManager.orePrices.add(new ModConfigManager.OrePrice(p.id, p.price));
        else old.price = p.price;
        ModConfigManager.saveOreConfig();
    }

    private static String validTeam(String value) { return value != null && (value.equals("red") || value.equals("blue")) ? value : "all"; }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static void requireText(String value, String label) {
        if (value == null || value.isBlank() || value.length() > 128) throw new IllegalArgumentException("Некорректное поле: " + label);
    }
}
