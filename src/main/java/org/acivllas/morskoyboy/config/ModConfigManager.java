package org.acivllas.morskoyboy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ModConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_DIR = new File(FMLPaths.CONFIGDIR.get().toFile(), "MorskoyBoy");
    private static final File MARKET_FILE = new File(CONFIG_DIR, "MarketConfig.json");
    private static final File NABOR_FILE = new File(CONFIG_DIR, "NaborConfig.json");
    private static final File ORE_FILE = new File(CONFIG_DIR, "OreConfig.json");

    public static List<MarketProduct> marketProducts = new ArrayList<>();
    public static List<KitDefinition> kitDefinitions = new ArrayList<>();
    public static List<OrePrice> orePrices = new ArrayList<>();

    public static class MarketProduct {
        public String id;
        public String name;
        public int price;
        public String category;
        public String icon;
        public String blockId;
        public String itemNbt;
        public String nbt;
        public String team;

        public MarketProduct(String id, String name, int price, String category, String icon, String blockId, String nbt, String team) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.icon = icon;
            this.blockId = blockId;
            this.nbt = nbt;
            this.team = team != null ? team : "all";
        }
    }

    public static class KitItem {
        public String item;
        public int count;
        public String nbt; // Добавленное поле NBT

        public KitItem(String item, int count) {
            this.item = item;
            this.count = count;
            this.nbt = "";
        }

        public KitItem(String item, int count, String nbt) {
            this.item = item;
            this.count = count;
            this.nbt = nbt != null ? nbt : "";
        }
    }

    public static class KitDefinition {
        public String id;
        public String name;
        public int price;
        public String category;
        public String icon;
        public int cooldownSeconds;
        public List<KitItem> items;
        public String team;

        public KitDefinition(String id, String name, int price, String category, String icon, int cooldownSeconds, List<KitItem> items, String team) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.icon = icon;
            this.cooldownSeconds = cooldownSeconds;
            this.items = items;
            this.team = team != null ? team : "all";
        }
    }

    public static class OrePrice {
        public String id;
        public int price;

        public OrePrice(String id, int price) {
            this.id = id;
            this.price = price;
        }
    }

    public static void register() {
        if (!CONFIG_DIR.exists()) {
            CONFIG_DIR.mkdirs();
        }
        loadMarketConfig();
        loadNaborConfig();
        loadOreConfig();
    }

    private static void loadMarketConfig() {
        if (!MARKET_FILE.exists()) {
            marketProducts.add(new MarketProduct("plane", "Тяжелый Самолет", 5000, "air", "morskoyboy:textures/gui/preview_plane.png", "minecraft:iron_block", "", "all"));
            marketProducts.add(new MarketProduct("turret", "Базовая Турель", 2000, "defense", "morskoyboy:textures/gui/preview_turret.png", "morskoyboy:alarm_block", "{ownerTeam:\"blue\"}", "blue"));
            marketProducts.add(new MarketProduct("bmd4", "БМД-4 Гусеничная", 8000, "defense", "morskoyboy:textures/gui/preview_bmd4.png", "minecraft:chest", "{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",Count:64b}]}", "red"));
            saveToFile(MARKET_FILE, marketProducts);
        } else {
            try (Reader reader = new InputStreamReader(new FileInputStream(MARKET_FILE), StandardCharsets.UTF_8)) {
                marketProducts = GSON.fromJson(reader, new TypeToken<List<MarketProduct>>(){}.getType());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void loadNaborConfig() {
        if (!NABOR_FILE.exists()) {
            List<KitItem> weaponItems = List.of(
                    new KitItem("minecraft:iron_sword", 1, "{Damage:0,Enchantments:[{id:\"minecraft:sharpness\",lvl:1s}]}"), // Пример с NBT по умолчанию
                    new KitItem("minecraft:shield", 1, "")
            );
            List<KitItem> ammoItems = List.of(new KitItem("minecraft:arrow", 32, ""));

            kitDefinitions.add(new KitDefinition("warrior_kit", "Набор Воина", 1500, "weapons", "morskoyboy:textures/gui/preview_plane.png", 300, weaponItems, "all"));
            kitDefinitions.add(new KitDefinition("archer_ammo", "Запас Стрел", 500, "ammo", "morskoyboy:textures/gui/preview_turret.png", 60, ammoItems, "all"));

            saveToFile(NABOR_FILE, kitDefinitions);
        } else {
            try (Reader reader = new InputStreamReader(new FileInputStream(NABOR_FILE), StandardCharsets.UTF_8)) {
                kitDefinitions = GSON.fromJson(reader, new TypeToken<List<KitDefinition>>(){}.getType());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void loadOreConfig() {
        if (!ORE_FILE.exists()) {
            orePrices.add(new OrePrice("minecraft:raw_iron", 150));
            orePrices.add(new OrePrice("minecraft:raw_gold", 300));
            orePrices.add(new OrePrice("minecraft:raw_copper", 80));
            orePrices.add(new OrePrice("minecraft:diamond", 1000));
            orePrices.add(new OrePrice("minecraft:emerald", 800));
            orePrices.add(new OrePrice("minecraft:iron_ingot", 100));
            orePrices.add(new OrePrice("minecraft:gold_ingot", 200));
            orePrices.add(new OrePrice("minecraft:copper_ingot", 50));
            saveToFile(ORE_FILE, orePrices);
        } else {
            try (Reader reader = new InputStreamReader(new FileInputStream(ORE_FILE), StandardCharsets.UTF_8)) {
                orePrices = GSON.fromJson(reader, new TypeToken<List<OrePrice>>(){}.getType());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void saveMarketConfig() { saveToFile(MARKET_FILE, marketProducts); }
    public static void saveNaborConfig() { saveToFile(NABOR_FILE, kitDefinitions); }
    public static void saveOreConfig() { saveToFile(ORE_FILE, orePrices); }

    private static void saveToFile(File file, Object data) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}